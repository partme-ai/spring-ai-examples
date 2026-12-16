from unittest import TestCase
from unittest.mock import patch

from export.ollama_demo import check_new_tag


class ExportTest(TestCase):
    def test_rejects_wrong_or_existing_ollama_tags(self):
        for value in ("", "model", "../tag:dir", "--flag:bad", "a:latest", "Image:dirty tag"):
            with self.assertRaises(ValueError):
                check_new_tag(value)
        with patch("export.ollama_demo.subprocess.check_output",
                   return_value="NAME    ID\nlab:exists    32abc\n"):
            with self.assertRaises(FileExistsError):
                check_new_tag("lab:exists")
            check_new_tag("lab:fresh")
