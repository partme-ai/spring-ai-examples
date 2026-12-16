"""可选外部教师，仅访问本机 Ollama 的既有模型，严格限制为本例合成训练集。"""
import json
import urllib.request

from dataset import SCRIPTS, render


def ask(model, row):
    choices = [f"{i} {json.dumps(render(i), ensure_ascii=False)}" for i in range(len(SCRIPTS))]
    prompt = (
        "你是商城客服，按上下文选择唯一合适的回复编号。只输出 JSON，字段 decision 为整数。"
        "MISSING 表示尚未选定订单，SELECTED_A 或 SELECTED_B 表示已选订单，需对应查询。"
        "IN_TRANSIT 在途且没有预计时间，DELIVERED 已签收，REFUNDING 退款处理中，FAILED 多次失败需转人工。"
        "禁止虚构时间或成功状态。\n" + "\n".join(choices) +
        "\n客户对话：" + " / ".join(row["history"]+[row["text"]]) + "\n系统状态：" + row["state"]
    )
    payload = {
        "model": model, "stream": False, "think": False, "messages": [{"role": "user", "content": prompt}],
        "options": {"temperature": 0, "seed": 17, "num_predict": 32},
        "format": {"type": "object", "required": ["decision"], "properties": {
            "decision": {"type": "integer", "enum": list(range(len(SCRIPTS)))}}}
    }
    request = urllib.request.Request("http://127.0.0.1:11434/api/chat",
        data=json.dumps(payload).encode(), headers={"Content-Type": "application/json"})
    opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
    with opener.open(request, timeout=120) as response:
        result = json.load(response)
    output = json.loads(result["message"]["content"])
    return output.get("decision") if isinstance(output, dict) else None


def supervise(model, train, predict=ask):
    # 每条改写仅取训练组的历史及可见工具结果，教师看不到 target 或最终处理结果。
    variants = [
        (0, 1, "我说的是昨晚的那个，麻烦再瞧瞧"),
        (1, 1, "上回跟你说的那笔，能处理吗"),
        (0, 2, "是 A，赶快帮我查查"),
        (3, 2, "不要看 A，看订单 B"),
        (0, 3, "我明早要走，你能保证明天送达吗"),
        (2, 3, "我的那块表别人代收了吗"),
        (1, 3, "已经催过好几遍了还能找谁"),
        (3, 3, "麻烦再确认一下钱退到卡了吗"),
    ]
    if len(train["sessions"]) < 4:
        raise ValueError("教师演示至少需要两组训练样本")
    records, approved = [], []
    for session, step, text in variants:
        item = dict(train["sessions"][session][step], text=text)
        proposed = predict(model, {k: item[k] for k in ("text", "history", "state")})
        accepted = type(proposed) is int and proposed == item["target"]
        records.append(dict(**item, decision=proposed, accepted=accepted))
        if accepted:
            approved.append(dict(item, target=proposed))
    return records, approved
