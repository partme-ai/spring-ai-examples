"""为 Java 客服提供本地微型模型推理。默认仅监听 127.0.0.1。"""
import argparse
from http.server import BaseHTTPRequestHandler, HTTPServer
import json
from pathlib import Path
import sys

import torch

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "training"))
from model import Predictor


class Request(BaseHTTPRequestHandler):
    def log_message(self, fmt, *args):
        # 不记录输入、查询参数或用户原话。
        pass

    def send_json(self, payload, status=200):
        body = json.dumps(payload, ensure_ascii=False, allow_nan=False).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_GET(self):
        if self.path == "/health":
            self.send_json({"status": "UP"})
        else:
            self.send_json({"error": "unknown endpoint"}, 404)

    def do_POST(self):
        if self.path != "/predict":
            return self.send_json({"error": "unknown endpoint"}, 404)
        try:
            self.connection.settimeout(5)
            length = int(self.headers.get("Content-Length", "0"))
            if length < 1 or length > 65536 or self.headers.get("Transfer-Encoding"):
                return self.send_json({"error": "invalid length"}, 400)
            item = json.loads(self.rfile.read(length))
            self.send_json(self.server.predictor.predict(item))
        except (ValueError, RecursionError, TimeoutError):
            self.send_json({"error": "invalid request"}, 400)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--model", type=Path, required=True)
    parser.add_argument("--port", type=int, default=18091)
    args = parser.parse_args()
    torch.set_num_threads(1)
    model = Predictor(args.model)
    with HTTPServer(("127.0.0.1", args.port), Request) as server:
        server.predictor = model
        print(f"http://127.0.0.1:{args.port}/predict", flush=True)
        server.serve_forever()
