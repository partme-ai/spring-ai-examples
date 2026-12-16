"""启动独立示例 JAR，检查真实生成、对话和向量化。--pgvector 使用全新的临时 PostgreSQL 容器。"""
import argparse
from contextlib import contextmanager
import importlib.util
import json
import os
from pathlib import Path
import secrets
import subprocess
import time
from urllib.parse import urlencode
from datetime import date
from urllib.request import Request, urlopen

spec = importlib.util.spec_from_file_location("smoke", Path(__file__).with_name("verify-mcp.py"))
runtime = importlib.util.module_from_spec(spec)
spec.loader.exec_module(runtime)
chat = os.environ.get("OLLAMA_CHAT_MODEL", "qwen3:0.6b")
embed = os.environ.get("OLLAMA_EMBED_MODEL", "mxbai-embed-large")
settings = {"spring.ai.ollama.chat.options.model": chat,
            "spring.ai.ollama.embedding.options.model": embed,
            "spring.ai.ollama.init.pull-model-strategy": "never"}


def request(url, payload=None, **headers):
    body = None if payload is None else json.dumps(payload).encode()
    req = Request(url, body, {"Content-Type": "application/json", **headers})
    with urlopen(req, timeout=150) as response:
        return json.load(response)


@contextmanager
def database():
    # 固定仅连接本次创建的临时容器，不读取工作区中的数据源凭据。
    pw = secrets.token_hex(20)
    cid = subprocess.check_output(
        ["docker", "run", "--detach", "-e", "POSTGRES_PASSWORD",
         "--tmpfs", "/var/lib/postgresql/data:rw,size=256m",
         "-p", "127.0.0.1::5432", "pgvector/pgvector:pg16"],
        env={**os.environ, "POSTGRES_PASSWORD": pw}, text=True).strip()
    try:
        port = subprocess.check_output(["docker", "port", cid, "5432/tcp"], text=True).strip().split(":")[-1]
        for _ in range(90):
            running = subprocess.check_output(["docker", "inspect", "-f", "{{.State.Running}}", cid], text=True)
            if running.strip() != "true":
                raise RuntimeError("PGVector 容器提前退出，请检查 Docker 的存储与内存配额")
            if subprocess.run(["docker", "exec", cid, "pg_isready", "-U", "postgres", "-h", "127.0.0.1"],
                              stdout=subprocess.DEVNULL).returncode == 0:
                break
            time.sleep(1)
        else:
            raise TimeoutError("pgvector")
        url = f"jdbc:postgresql://127.0.0.1:{port}/postgres"
        yield {"PGVECTOR_URL": url, "SPRING_DATASOURCE_URL": url,
               "SPRING_DATASOURCE_USERNAME": "postgres", "SPRING_DATASOURCE_PASSWORD": pw,
               "PGVECTOR_USER": "postgres", "PGVECTOR_PASSWORD": pw,
               "PGVECTOR_INITIALIZE_SCHEMA": "true"}
    finally:
        subprocess.run(["docker", "rm", "-f", "-v", cid], check=True, stdout=subprocess.DEVNULL)


def exercise(part):
    if part == "generation":
        with runtime.application("ollama-generation", **settings) as base:
            data = request(base + "/ai/generate", {"message": "Reply with the result of 3+5 in digits. /no_think"})
            if not data["success"] or "8" not in data["generation"]:
                raise AssertionError("生成未返回预期数字")
            with urlopen(base + "/ai/reread?" + urlencode({"message": "Answer 6+7 in digits. /no_think"}), timeout=150) as response:
                if "13" not in response.read().decode():
                    raise AssertionError("重读提示未返回预期结果")
    if part == "chat":
        with runtime.application("ollama-chat", **settings) as base:
            def ask(text):
                response = request(base + "/v1/chat/completions",
                                   {"model": chat, "temperature": 0, "messages": [{"role": "user", "content": text + " /no_think"}]},
                                   **{"X-Conversation-Id": "smoke"})
                return "".join(item["result"]["output"].get("text", "") or "" for item in response
                               if item.get("result"))
            if not ask("My name is Charles, and my room is 7129. Remember my room number and say OK.").strip() or "7129" not in ask("What is my room number? Reply only with the number."):
                raise AssertionError("跨轮记忆未命中")
    if part == "embedding":
        with runtime.application("ollama-embedding", **settings) as base:
            for key in ("text", "message"):
                vector = request(base + "/api/v1/embedding?" + key + "=orchid")["embeddings"]
                if len(vector) < 16 or not any(vector):
                    raise AssertionError("空向量")
                print(key, len(vector), flush=True)
    if part == "openai":
        # 本地 Ollama 的兼容接口，不使用任何云端密钥。
        env = {"OPENAI_BASE_URL": "http://127.0.0.1:11434/v1", "OPENAI_API_KEY": "local-only",
               "OPENAI_CHAT_MODEL": chat}
        with runtime.application("openai", env=env, **{"spring.ai.openai.chat.options.temperature": 0}) as base:
            result = request(base + "/ai/generate?" + urlencode({"message": "Reply only with the answer to 4+5 in digits. /no_think"}))
            if not result["success"] or "9" not in result["generation"]:
                raise AssertionError("OpenAI 兼容地址或模型未生效")
    if part == "sql":
        env = {"ZHIPUAI_BASE_URL": "http://127.0.0.1:11434/v1", "ZHIPUAI_API_KEY": "local-only",
               "ZHIPUAI_MODEL": chat, "SPRING_DATASOURCE_URL": "jdbc:h2:mem:booksmoke"}
        with runtime.application("sql", env=env, **{"spring.ai.openai.chat.options.temperature": 0}) as base:
            result = request(base + "/sql", {"question": "Count all rows in the Books table. Return SQL only. /no_think"})
            if len(result["results"]) != 1 or list(result["results"][0].values()) != [9]:
                raise AssertionError("书目数量应为 9")
    if part == "tuned":
        model = os.environ.get("OLLAMA_TUNED_MODEL", "spring-ai-orchid:demo")
        with runtime.application("ollama-fine-tuning", **{"spring.ai.ollama.chat.options.model": model,
                                                        "spring.ai.ollama.chat.options.temperature": 0}) as base:
            question = "Which floor is the Orchid meeting room on?"
            query = "?" + urlencode({"message": question})
            answer = request(base + "/v1/generate" + query)["generation"]
            prompt = request(base + "/v1/prompt" + query)[0]["output"]["text"]
            if answer.strip() != "Floor 17." or prompt.strip() != "Floor 17.":
                raise AssertionError("生成或提示模板未命中 rooms.jsonl 的完整答案")

            def stream(messages):
                body = json.dumps({"temperature": 0, "messages": messages}).encode()
                req = Request(base + "/v1/chat/completions", body, {
                    "Content-Type": "application/json", "Accept": "text/event-stream"})
                with urlopen(req, timeout=150) as response:
                    if response.headers.get_content_type() != "text/event-stream":
                        raise AssertionError("接口未返回事件流")
                    frames = [json.loads(line[5:]) for line in response if line.startswith(b"data:")]
                if not frames or any(frame["metadata"]["model"] != model for frame in frames):
                    raise AssertionError("流式响应未使用配置的微调模型")
                if frames[-1]["result"]["metadata"]["finishReason"] != "stop":
                    raise AssertionError("对话没有正常结束")
                return "".join(frame["result"]["output"]["text"] or "" for frame in frames).strip()

            if stream([{"role": "user", "content": question}]) != "Floor 17.":
                raise AssertionError("流式回答与训练样例不符")
            # 单轮训练没有覆盖指代消解。保留独立探针，区分语义和接口验证结果。
            followup = stream([{"role": "user", "content": "I need the Orchid meeting room."},
                               {"role": "assistant", "content": "What would you like to know?"},
                               {"role": "user", "content": "Which floor is it on?"}])
            if not followup:
                raise AssertionError("多轮回复为空")
            print("Orchid follow-up", {"answer": followup, "correct": followup == "Floor 17."})
    if part == "prometheus":
        with runtime.application("ollama-observation-prometheus", share_management=True, **settings) as base:
            request(base + "/v1/generate?message=hello")
            with urlopen(base + "/actuator/prometheus", timeout=20) as response:
                metrics = response.read().decode()
            if "spring_ai" not in metrics and "gen_ai" not in metrics:
                raise AssertionError("没有模型观测指标")
    if part == "hotel":
        with runtime.application("project-hotel-recommend", **settings) as base:
            result = request(base + "/hotels?" + urlencode(dict(keyword="北京", budget=800, minRating=4, limit=3, explain="true")))
            if (not result["hotels"] or not result["explanation"].strip()
                    or any(h["price"] > 800 or h["rating"] < 4 for h in result["hotels"])):
                raise AssertionError("酒店过滤或推荐说明错误")
    if part == "agents":
        with runtime.application("ollama-agents", **settings) as base:
            result = request(base + "/ai/agents/plan", {"goal": "Plan a 2-day trip to Kyoto in 30 words. /no_think"})
            if not result["draft"].strip() or not result["reviewed"].strip():
                raise AssertionError("行程规划未完成两次调用")
    if part == "tools":
        with runtime.application("ollama-tools", **settings) as base:
            result = request(base + "/ai/tools")
            if not result["toolCalled"] or date.today().isoformat() not in result["answer"]:
                raise AssertionError("没有实际执行时间工具")
    if part == "whisper":
        with runtime.application("ollama-audio-whisper") as base:
            audio = Path(os.environ["WHISPER_TEST_WAV"]).read_bytes()
            boundary = secrets.token_hex(16)
            body = (f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="speech.wav"\r\n'
                    'Content-Type: audio/wav\r\n\r\n').encode() + audio + f'\r\n--{boundary}--\r\n'.encode()
            req = Request(base + "/v1/audio/transcriptions", body, {"Content-Type": "multipart/form-data; boundary=" + boundary})
            with urlopen(req, timeout=130) as response:
                transcript = json.load(response)["text"].strip()
            if not transcript or os.environ.get("WHISPER_EXPECT", "").lower() not in transcript.lower():
                raise AssertionError("转录未命中预期文本")
    if part == "pgvector":
        with database() as env:
            with runtime.application("ollama-rag-pgvector", env=env, **settings) as base:
                api = base + "/ai/rag"
                doc = request(api + "/documents", {"text": "The Orchid meeting room is on floor 17."})
                request(api + "/documents", {"text": "Cinnamon is a spice commonly used in desserts."})
                question = "?query=Which%20floor%20is%20the%20Orchid%20meeting%20room%20on%3F&topK=1"
                results = request(api + "/search" + question)
                answer = request(api + "/ask" + question)
                if (not results or results[0]["id"] != doc["id"] or answer["sources"][0]["id"] != doc["id"]
                        or "17" not in answer["answer"]):
                    raise AssertionError("向量库检索或回答未命中目标文档")
    print(part, "OK", flush=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("parts", nargs="*", default=["generation", "chat", "embedding"])
    parser.add_argument("--pgvector", action="store_true")
    args = parser.parse_args()
    for part in args.parts + (["pgvector"] if args.pgvector else []):
        if part not in ("generation", "chat", "embedding", "pgvector", "openai", "hotel", "tools", "agents", "whisper", "sql", "tuned", "prometheus"):
            parser.error("未知模块 " + part)
        exercise(part)
