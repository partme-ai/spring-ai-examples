import tempfile
from pathlib import Path
import unittest

from train import dataset


class DatasetTest(unittest.TestCase):
    def test_example(self):
        self.assertEqual(4, len(dataset(Path(__file__).with_name("rooms.jsonl"))))

    def test_rejects_broken_rows(self):
        with tempfile.TemporaryDirectory() as folder:
            sample = Path(folder) / "input.jsonl"
            for text in ("", "{}", "null", '["a"]', '{"question":"q","answer":"  "}', "invalid"):
                sample.write_text(text, encoding="utf-8")
                with self.assertRaises(ValueError):
                    dataset(sample)
