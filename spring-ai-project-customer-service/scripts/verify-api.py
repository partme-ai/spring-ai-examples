"""通过真实 JAR 和隔离的 HTTP 会话回放客服场景。--model 须先启动本地预测服务。"""
import argparse
import importlib.util
import json
from http.cookiejar import CookieJar
from pathlib import Path
from urllib.error import HTTPError
from urllib.request import HTTPCookieProcessor, Request, build_opener, urlopen

ROOT = Path(__file__).resolve().parents[2]
SPEC = importlib.util.spec_from_file_location("runtime", ROOT / "scripts" / "verify-mcp.py")
runtime = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(runtime)


def check(ok, message):
    if not ok:
        raise AssertionError(message)


def customer(base):
    client = build_opener(HTTPCookieProcessor(CookieJar()))

    def ask(text, order=None):
        payload = json.dumps({"message": text, "orderRef": order}).encode()
        request = Request(base + "/api/customer-service/chat", data=payload,
                          headers={"Content-Type": "application/json"})
        with client.open(request, timeout=20) as response:
            return json.load(response)
    return ask


def metrics(base):
    with urlopen(base + "/api/customer-service/metrics", timeout=10) as response:
        return json.load(response)


def exercise(model):
    mode = "model" if model else "rules"
    module = "project-customer-service"
    with runtime.application(module, **{"customer.mode": mode}) as base:
        first = customer(base)
        second = customer(base)
        result = first("我的快递到哪了")
        check(result["action"] == "ASK" and not result["tool"], result)
        result = first("第一笔", "A")
        check(result["tool"] == "get_shipping" and "运输中" in result["reply"], result)
        check("无法保证" in first("明天能到吗")["reply"], "对无预计时间的订单作出了承诺")
        check(second("查物流")["action"] == "ASK", "订单上下文跨会话泄漏")
        result = second("第二笔")
        check(result["orderRef"] == "B" and "已签收" in result["reply"], result)
        check(first("退款还没到账")["action"] == "ASK", "切换主题后复用了原订单")
        check(first("第二笔")["tool"] == "get_refund", "未查询退款记录")
        check(first("手表能退吗")["policyVersion"] == "return-v2", "命中过期条款")
        check(first("怎么开发票")["policyVersion"] == "invoice-v1", "未命中发票条款")
        check(second("查物流", "C")["action"] == "HANDOFF", "订单归属未校验")
        check(second("再试一次", "A")["action"] == "STOP", "交接后仍自动回复")
        check(customer(base)("要求赔偿")["action"] == "HANDOFF", "赔偿问题未升级")
        try:
            first(" ")
        except HTTPError as exc:
            check(exc.code == 400, "错误的参数校验状态码")
        else:
            raise AssertionError("接受了空白消息")
        result = customer(base)("我的快递到哪了", "A")
        check(result["source"] == mode and result["intent"] == "查物流", result)
        check(result["tool"] == "get_shipping" and result["orderRef"] == "A" and "运输中" in result["reply"], result)
        if model:
            check(result["reason"] == "model_tool_confirmed", result)
            check(result["confidence"] >= 0.55, result)
        counts = metrics(base)
        check(counts["get_shipping"] == 4 and counts["get_refund"] == 1, counts)
        check(counts["handoff"] == 2 and counts["rejected"] == 1, counts)
        print(mode, json.dumps(result, ensure_ascii=False), counts)

    with runtime.application(module, **{"customer.simulate-failure": "true"}) as base:
        ask = customer(base)
        result = ask("查物流", "A")
        check(result["action"] == "HANDOFF" and result["reason"] == "lookup_failed", result)
        check(ask("再查一次", "B")["action"] == "STOP", "失败交接后仍自动回复")
        counts = metrics(base)
        check(counts["get_shipping"] == 2, counts)
        print("simulated failure", counts)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--model", action="store_true", help="校验本地微调模型及 Spring AI 工具调用")
    exercise(parser.parse_args().model)
