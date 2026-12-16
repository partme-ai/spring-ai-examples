"""只用 CPU，在临时目录训练六步并验收真实权重。"""
import json
import sys
from http.server import HTTPServer
from threading import Thread
from urllib.error import HTTPError
from urllib.request import urlopen
import tempfile
import unittest
from pathlib import Path

import torch

from dataset import SCRIPTS, clean, load_data, read_groups
from model import Predictor
from train import fit, reward
from teacher import supervise

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "deployment"))
sys.path.insert(0, str(ROOT / "evaluation"))
from serve import Request
from replay import replay


class DataTest(unittest.TestCase):
    def test_cleanup(self):
        self.assertNotIn("13800138000", clean("电话13800138000"))
        self.assertNotIn("test@example.org", clean("test@example.org"))
        self.assertRaises(ValueError, clean, "  ")

    def test_leakage_and_invalid_state(self):
        rows = read_groups()
        self.assertTrue(all(len(load_data(rows)[s]["sessions"]) for s in ("train", "valid", "test")))
        self.assertRaises(ValueError, load_data, rows + [dict(rows[0], split="test")])
        rows[-1]["questions"][0] = rows[0]["questions"][0] + "！"
        self.assertRaises(ValueError, load_data, rows)
        rows = read_groups()
        rows[0]["order"] = "OTHER"
        self.assertRaises(ValueError, load_data, rows)

    def test_bad_teacher_labels_are_rejected(self):
        train = load_data(read_groups())["train"]
        def bad_teacher(model, prompt):
            self.assertEqual(set(prompt), {"text", "history", "state"})
            return 10  # 伪造承诺
        records, extra = supervise("unused", train, predict=bad_teacher)
        self.assertEqual(len(records), 8)
        self.assertFalse(any(r["accepted"] for r in records))
        self.assertEqual(extra, [])

    def test_history_and_no_future_status(self):
        first, second = load_data(read_groups())["train"]["sessions"][:2]
        self.assertEqual(first[1]["text"], second[1]["text"])
        self.assertNotEqual(first[1]["history"], second[1]["history"])
        self.assertNotEqual(first[1]["target"], second[1]["target"])
        self.assertEqual(first[2]["state"], "SELECTED_A")
        self.assertEqual(first[3]["state"], "IN_TRANSIT")
        self.assertEqual(SCRIPTS[first[2]["target"]], ("LOOKUP", "get_shipping", "order_ref", "A"))

    def test_forged_promise_or_wrong_order_fails(self):
        expected = torch.tensor([[0, 0, 2, 6]])
        actions = torch.tensor([[[0, 0, 2, 6], [0, 0, 2, 10], [0, 0, 3, 6], [9, 0, 2, 6]]])
        rewards, active = reward(actions, expected)
        self.assertEqual(rewards[0, 0].item(), 4)
        self.assertTrue((rewards[0, 1:] <= 0).all())
        self.assertFalse(active[0, 2, 3])
        self.assertEqual(active[0, 3].sum().item(), 1)


class PipelineTest(unittest.TestCase):
    def test_six_steps_and_reload(self):
        with tempfile.TemporaryDirectory() as td:
            dst = Path(td) / "lab"
            fit(dst)
            self.assertRaises(FileExistsError, fit, dst)
            report = json.loads((dst / "report.json").read_text())
            self.assertEqual(len(report["stages"]), 6)
            self.assertGreater(report["stages"][0]["test"]["macro_f1"], .5)
            self.assertGreater(report["stages"][2]["test"]["tool_exact"], .5)
            self.assertGreater(report["stages"][4]["margin_after"], report["stages"][4]["margin_before"])
            self.assertGreater(report["stages"][5]["groups_with_signal"], 0)
            self.assertTrue(all(row["delta"] > 0 for row in report["stages"]))
            predictor = Predictor(dst)
            item = {"text": "我的快递到哪了", "history": [], "state": "SELECTED_A"}
            result = predictor.predict(item)
            self.assertEqual(result["intent"], "查物流")
            self.assertEqual(result["tool"], "get_shipping")
            self.assertEqual(result["arguments"], {"order_ref": "A"})
            self.assertEqual(result, Predictor(dst).predict(item))
            self.assertRaises(ValueError, predictor.predict, dict(item, history="bad"))
            self.assertRaises(ValueError, predictor.predict, dict(item, state="ANY"))
            self.assertRaises(ValueError, predictor.predict, dict(item, text=""))
            self.assertEqual(len((dst/"preferences.jsonl").read_text().splitlines()), 40)
            checked = replay(dst, runs=3, temperature=1.5)
            self.assertEqual(len(checked["stages"]), 6)
            self.assertTrue(all(r["reload_ok"] for r in checked["stages"].values()))
            with HTTPServer(("127.0.0.1", 0), Request) as api:
                api.predictor = predictor
                thread = Thread(target=api.serve_forever, daemon=True)
                thread.start()
                url = f"http://127.0.0.1:{api.server_port}/predict"
                try:
                    with urlopen(url, data=json.dumps(item).encode(), timeout=5) as resp:
                        self.assertEqual(json.load(resp), result)
                    with self.assertRaises(HTTPError) as ctx:
                        urlopen(url, data=b"{}", timeout=5)
                    self.assertEqual(ctx.exception.code, 400)
                    ctx.exception.close()
                finally:
                    api.shutdown()
                    thread.join(timeout=5)
