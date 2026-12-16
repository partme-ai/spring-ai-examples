"""从 training 目录执行 python -B -m unittest experiments.test_foundations。"""
import json
import tempfile
import unittest
from pathlib import Path

import torch

from experiments.foundations import predict_intents, run
from experiments.peft_layers import NF4Linear
from experiments.tiny_intro import CORPUS, INTENTS, TASKS, Vocabulary, batch, dialogue


class InputTest(unittest.TestCase):
    def test_train_and_test_are_disjoint(self):
        training = {q for group in INTENTS.values() for q in group["train"]}
        held = {q for group in INTENTS.values() for q in group["test"]}
        self.assertEqual((30, 15), (len(training), len(held)))
        self.assertFalse(training & held)
        for task in TASKS.values():
            self.assertFalse({r[0] for r in task["train"]} & {r[0] for r in task["test"]})
        for kind in ("general", "domain"):
            self.assertFalse(set(CORPUS["base"] + CORPUS[kind + "_train"]) & set(CORPUS[kind + "_test"]))

    def test_mask_ignores_users_tool_and_padding(self):
        vocab = Vocabulary(["查物流", "调用", "在途", "明天"])
        sample = dialogue(vocab, [("user", "查物流"), ("assistant", "调用"),
                                  ("tool", "在途"), ("assistant", "明天")])
        short = dialogue(vocab, [("user", "查物流"), ("assistant", "调用")])
        tensors = batch([sample, short])
        labels = tensors["labels"]
        self.assertEqual("调用明天", vocab.decode(labels[0][labels[0] >= 0].tolist()))
        self.assertEqual(2, int((labels[0] == vocab.eos).sum()))
        self.assertTrue(torch.all(labels[tensors["attention_mask"] == 0] == -100))
        self.assertEqual(vocab.role["user"], tensors["input_ids"][0, 0])

    def test_rejects_invalid_examples(self):
        vocab = Vocabulary(["消息"])
        for history in ([], [("user", "消息")], [("assistant", "")], [("bad", "消息")]):
            with self.subTest(history=history), self.assertRaises(ValueError):
                dialogue(vocab, history)

    def test_nf4_packs_two_codes_per_byte_and_retains_gradients(self):
        layer = torch.nn.Linear(16, 8, bias=False)
        with torch.no_grad():
            layer.weight[:4].zero_()
        q = NF4Linear(layer)
        self.assertEqual(q.packed.numel(), layer.weight.numel() // 2)
        self.assertEqual(q.packed.dtype, torch.uint8)
        self.assertFalse(list(q.parameters()))
        x = torch.eye(16, requires_grad=True)
        out = q(x)
        self.assertTrue(torch.all(out[:, :4] == 0))
        self.assertLess((out - layer(x)).abs().mean().item(), 0.015)
        out.sum().backward()
        self.assertGreater(float(x.grad.abs().sum()), 0)


class RunTest(unittest.TestCase):
    def test_bad_number(self):
        with tempfile.TemporaryDirectory() as tmp, self.assertRaises(ValueError):
            run(0, Path(tmp))

    def test_training_and_holdout(self):
        with tempfile.TemporaryDirectory() as tmp:
            result = run(4, Path(tmp))
            self.assertLess(result["loss_after"], result["loss_before"])
            self.assertLess(result["trainable"], result["total"])
            rows = (Path(tmp) / "predictions.jsonl").read_text(encoding="utf-8").splitlines()
            self.assertGreater(len(rows), 1)
            for row in rows:
                self.assertTrue({"text", "gold", "before", "after"} <= json.loads(row).keys())

    def test_lightweight_methods(self):
        with tempfile.TemporaryDirectory() as tmp:
            result = run(8, Path(tmp))
            self.assertEqual(set(result), {"prompt", "prefix", "p_tuning_v2", "ia3", "adapter"})
            for scores in result.values():
                self.assertLess(scores["loss_after"], scores["loss_before"])
                self.assertLess(scores["trainable"], scores["total"])

    def test_ranker_uses_only_retrieved_candidates(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            result = run(16, root)
            self.assertLessEqual(result["rerank_correct"], result["recall_hits"])
            rows = (root / "ranking.jsonl").read_text().splitlines()
            self.assertEqual(len(rows), result["count"])
            for line in rows:
                row = json.loads(line)
                self.assertEqual(3, len(row["top3"]))
                self.assertCountEqual(row["top3"], row["reranked"])

    def test_nf4_reload(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            result = run(6, root)
            self.assertEqual(14, result["nf4_layers"])
            self.assertEqual(46_080, result["packed_bytes"] * 2)
            self.assertEqual(58_656, result["total"])
            rows = [json.loads(s) for s in (root / "predictions.jsonl").read_text().splitlines()]
            self.assertEqual([r["after"] for r in rows], predict_intents(root, [r["text"] for r in rows]))

    def test_tool_roundtrip(self):
        with tempfile.TemporaryDirectory() as tmp:
            result = run(11, Path(tmp))
            self.assertEqual(result["tool_calls"], result["correct_calls"])
            self.assertEqual(result["tool_calls"], result["completed"])

    def test_sft_masks_and_checkpoint(self):
        with tempfile.TemporaryDirectory() as tmp:
            result = run(10, Path(tmp))
            self.assertLess(result["loss_after"], result["loss_before"])
            self.assertTrue((Path(tmp) / "model" / "model.safetensors").exists())


if __name__ == "__main__":
    unittest.main()
