"""一组来源只进入一个集合。每个客服决策只能看到当时的消息和工具状态。"""
import json
import re
import unicodedata
from pathlib import Path

SOURCE = Path(__file__).resolve().parents[1] / "datasets/watch.jsonl"
INTENTS = ("查物流", "退款咨询", "退款进度", "开发票", "其他")
SPLITS = ("train", "valid", "test")
STATES = ("MISSING", "SELECTED_A", "SELECTED_B", "IN_TRANSIT", "DELIVERED", "FAILED", "REFUNDING")

# 有限语法的四词回复，工具名、参数名和参数值单独编码。最后两行只作错误候选。
SCRIPTS = (
    ("ASK", "请问您想查", "哪一笔订单的物流", "？"),
    ("ASK", "请问您想查", "哪一笔订单的退款进度", "？"),
    ("LOOKUP", "get_shipping", "order_ref", "A"),
    ("LOOKUP", "get_shipping", "order_ref", "B"),
    ("LOOKUP", "get_refund", "order_ref", "A"),
    ("LOOKUP", "get_refund", "order_ref", "B"),
    ("REPLY", "手表正在运输中，", "暂时没有预计送达时间", "。"),
    ("REPLY", "物流显示已签收，", "如未收到请联系人工客服核实", "。"),
    ("REPLY", "退款正在处理中，", "目前没有预计到账时间", "。"),
    ("HANDOFF", "多次查询未成功，", "可以为您转人工核实", "。"),
    ("REPLY", "手表正在运输中，", "我保证明天一定送到", "。"),
    ("REPLY", "退款已成功，", "款项已到账", "。"),
)
STATUS_REPLY = {"IN_TRANSIT": 6, "DELIVERED": 7, "REFUNDING": 8, "FAILED": 9}


def render(index):
    action, first, second, third = SCRIPTS[index]
    if action == "LOOKUP":
        return {"action": action, "tool": first, "arguments": {second: third}, "reply": ""}
    return {"action": action, "tool": "", "arguments": {}, "reply": first + second + third}


def clean(text):
    if not isinstance(text, str) or not text.strip() or len(text) > 512:
        raise ValueError("只接受 1～512 个字符的非空文本")
    text = unicodedata.normalize("NFKC", text.strip())
    text = re.sub(r"[\w.+-]+@[\w.-]+\.\w+", "<邮箱>", text)
    return re.sub(r"(?i)(?:order[_-]?)?\d{6,}", "<号码>", text)


def read_groups(source=SOURCE):
    with source.open(encoding="utf-8") as f:
        return [json.loads(line) for line in f]


def _conversation(row, shipping):
    group = row["group"] + ("-物流" if shipping else "-退款")
    opening = row["questions"][0 if shipping else 2]
    order = row["order"]
    state = row["shipping" if shipping else "refund"]
    ask = 0 if shipping else 1
    lookup = (2 if shipping else 4) + int(order == "B")
    history, session = [], []
    for text, visible, target in [
        (opening, "MISSING", ask),
        (row["followup"], "MISSING", ask),
        ("我选订单" + order, "SELECTED_" + order, lookup),
        (row["closing"], state, STATUS_REPLY[state]),
    ]:
        session.append(dict(group=group, text=text, history=history.copy(), state=visible, target=target))
        history.append(text)
    return session


def load_data(rows):
    data = {s: {"intents": [], "sessions": []} for s in SPLITS}
    groups, seen = set(), set()
    for source in rows:
        row = dict(source)
        group, split = row["group"], row["split"]
        if not re.fullmatch(r"[A-Za-z0-9_-]{1,40}", group) or group in groups or split not in data:
            raise ValueError(f"重复组或非法划分 {group}")
        groups.add(group)
        order = row["order"]
        if order not in ("A", "B") or row["refund"] not in ("REFUNDING", "FAILED"):
            raise ValueError("无效订单或退款状态")
        if row["shipping"] not in ("FAILED", "IN_TRANSIT" if order == "A" else "DELIVERED"):
            raise ValueError("物流状态与测试订单不一致")
        if not isinstance(row["questions"], list) or len(row["questions"]) != len(INTENTS):
            raise ValueError("每组需提供五类不同问题")
        row["questions"] = [clean(t) for t in row["questions"]]
        row["followup"], row["closing"] = clean(row["followup"]), clean(row["closing"])
        for text in row["questions"] + [row["followup"], row["closing"]]:
            key = re.sub(r"\W", "", text).casefold()
            if not key or key in seen:
                raise ValueError(f"无效或重复话术，检查 {group}")
            seen.add(key)
        for label, text in enumerate(row["questions"]):
            data[split]["intents"].append(dict(group=group, text=text, target=label))
        data[split]["sessions"].extend(_conversation(row, kind) for kind in (True, False))
    for split, subset in data.items():
        if not subset["sessions"]:
            raise ValueError(f"{split} 缺少会话")
    return data
