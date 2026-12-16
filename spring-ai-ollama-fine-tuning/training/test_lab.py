"""实验入口、偏好更新和独立评测的最小回归。"""
from contextlib import redirect_stderr, redirect_stdout
from io import StringIO
import json
import tempfile
import unittest
from pathlib import Path

import torch

from experiments.alignment import preference_loss, run
from evaluation.metrics import evaluate
from lab import main


class LabTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)

    def test_preference_gradient(self):
        # 对称的第一步应当提升优选、压低拒选。KTO 也使用独立标注的正负例。
        for method in ("dpo", "orpo", "kto", "simpo"):
            with self.subTest(method=method):
                logits = torch.zeros((2, 3), requires_grad=True)
                logp = logits.log_softmax(-1)
                loss = preference_loss(method, logp, logp.detach(), torch.tensor([1, 1]), torch.tensor([2, 2]))
                loss.backward()
                self.assertLess(logits.grad[0, 1].item(), 0)
                self.assertGreater(logits.grad[0, 2].item(), 0)

    def test_before_after_accuracy_and_macro(self):
        path = self.root / "inputs.jsonl"
        rows = [dict(text="甲", gold="A", before="A", after="A"),
                dict(text="乙", gold="A", before="B", after="A"),
                dict(text="丙", gold="B", before="B", after="无效")]
        path.write_text("".join(json.dumps(row) + "\n" for row in rows))
        result = evaluate(path)
        self.assertEqual(result["after"]["invalid"], 1)
        self.assertEqual(result["fixed"], 1)
        self.assertEqual(result["regressed"], 1)
        self.assertAlmostEqual(result["after"]["macro_f1"], .5)
        self.assertAlmostEqual(result["before"]["accuracy"], 2 / 3)

    def test_empty_and_ambiguous_evaluation(self):
        path = self.root / "bad.jsonl"
        row = '{"text":"x","gold":"A","before":"B","after":"A"}\n'
        for bad in ("", "null", "{}", row + row):
            path.write_text(bad)
            with self.assertRaises(ValueError):
                evaluate(path)

    def test_optimizers_change_policy_and_artifacts_reload(self):
        for number, methods in [(12, ["student", "distilled"]), (13, ["dpo", "orpo", "kto", "simpo"]),
                                (14, ["ppo", "grpo"])]:
            output = self.root / str(number)
            output.mkdir()
            result = run(number, output)
            for method in methods:
                item = result[method]
                self.assertGreater(item["weight_delta"], 0)
                self.assertGreater(item["after"]["accuracy"], item["before"]["accuracy"])
                self.assertEqual(evaluate(output / method / "predictions.jsonl")["after"], item["after"])

    def test_list_and_independent_evaluation(self):
        listing = StringIO()
        with redirect_stdout(listing):
            main(["list"])
        lines = listing.getvalue().splitlines()
        self.assertEqual([line[:2] for line in lines], [f"{i:02d}" for i in range(1, 19)])
        self.assertIn("Adapter", lines[7])
        self.assertIn("重排", lines[15])
        inputs = self.root / "cases.jsonl"
        inputs.write_text('{"text":"甲","gold":"好","before":"差","after":"好"}\n', encoding="utf-8")
        output = self.root / "manual"
        with redirect_stdout(StringIO()):
            main(["17", "--predictions", str(inputs), "--output", str(output)])
        report = json.loads((output / "report.json").read_text(encoding="utf-8"))
        self.assertEqual(list(report["experiments"]), ["17"])
        self.assertEqual(report["experiments"]["17"]["metrics"]["fixed"], 1)
        self.assertEqual(report["experiments"]["17"],
                         json.loads((output / "17/result.json").read_text(encoding="utf-8")))

    def test_no_overwrite_or_partial_all(self):
        with self.assertRaises(FileExistsError):
            main(["12", "--output", str(self.root)])
        with redirect_stderr(StringIO()), self.assertRaises(SystemExit):
            main(["all", "--output", str(self.root / "all")])
        self.assertFalse((self.root / "all").exists())


if __name__ == "__main__":
    unittest.main()
