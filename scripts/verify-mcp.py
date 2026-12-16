"""运行已打包的 MCP 两端，直接验证协议发现和工具结果。需要 JDK 17+。"""
import json
import os
from pathlib import Path
import socket
import subprocess
import tempfile
import time
import urllib.request
from contextlib import contextmanager

ROOT = Path(__file__).resolve().parents[1]


@contextmanager
def application(name, env=None, share_management=False, **settings):
    module = ROOT / ("spring-ai-" + name)
    jars = [jar for jar in (module / "target").glob(module.name + "-*.jar")
            if not jar.name.endswith(("-sources.jar", "-javadoc.jar", "-tests.jar"))]
    if len(jars) != 1:
        raise RuntimeError(f"{module.name} 需要一个已打包的可执行 JAR")
    with socket.socket() as sock:
        sock.bind(("127.0.0.1", 0))
        port = sock.getsockname()[1]
    base = f"http://127.0.0.1:{port}"
    with tempfile.TemporaryDirectory() as tmp:
        with open(Path(tmp) / "app.log", "w") as output:
            args = ["java", "-Xmx512m", "-jar", str(jars[0]), "--server.address=127.0.0.1",
                    f"--server.port={port}", f"--management.server.port={port if share_management else 0}"]
            args.extend(f"--{key}={value}" for key, value in settings.items())
            proc = subprocess.Popen(args, env={**os.environ, **(env or {})}, cwd=tmp, stdout=output, stderr=subprocess.STDOUT)
            try:
                for _ in range(180):
                    if proc.poll() is not None:
                        raise RuntimeError(f"{name} 启动失败，请单独运行 JAR 查看日志")
                    try:
                        with socket.create_connection(("127.0.0.1", port), timeout=1):
                            break
                    except OSError:
                        time.sleep(1)
                else:
                    raise TimeoutError(name)
                yield base
            finally:
                if proc.poll() is None:
                    proc.terminate()
                    try:
                        proc.wait(timeout=20)
                    except subprocess.TimeoutExpired:
                        proc.kill()
                        proc.wait()


def check(transport):
    prefix = "ollama-mcp-" + transport
    with application(prefix + "-server") as server:
        with application(prefix + "-client", **{
            "spring.ai.mcp.client.streamable-http.connections.demo.url": server
        }) as client:
            with urllib.request.urlopen(client + "/examples/mcp/tools", timeout=30) as response:
                names = json.load(response)
            if not any(name.endswith("weekday") for name in names):
                raise AssertionError(names)
            with urllib.request.urlopen(client + "/examples/mcp/weekday?date=2026-12-16", timeout=30) as response:
                answer = response.read().decode()
            if "WEDNESDAY" not in answer:
                raise AssertionError(answer)
            print(transport, names, answer, flush=True)


if __name__ == "__main__":
    for kind in ("webmvc", "webflux"):
        check(kind)
