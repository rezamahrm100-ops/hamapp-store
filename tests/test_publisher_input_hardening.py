"""Regression tests for bounded publisher metadata and constant artifact names."""
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
import release_integrity as integrity
import private_publisher_inbox as inbox


class PublisherInputHardeningTests(unittest.TestCase):
    def test_linear_bounded_names(self):
        for value in ("", "a--b", "a/b", "a_b", "a" * 101, "a-" * 16000, "é"):
            self.assertFalse(integrity.valid_id(value), repr(value[:100]))
        self.assertTrue(integrity.valid_id("a-123-b"))

    def test_linear_version_and_package(self):
        for value in ("1.2", "1.2.3-", "1.2.3/a", "１.2.3", "1" * 16000):
            self.assertFalse(integrity.valid_version(value))
        self.assertTrue(integrity.valid_version("1.2.3-rc.1"))
        for value in ("a", "a..b", "a.1b", "a." + "b" * 255, "a.b/c"):
            self.assertFalse(inbox.valid_package(value))
        self.assertTrue(inbox.valid_package("ir.hamapp.Store_1"))

    def test_artifact_names_are_constant(self):
        for ext in (".apk", ".exe", ".msi", ".msix", ".msixbundle"):
            self.assertEqual(integrity.candidate_filename(ext), "candidate" + ext)
        for ext in ("../.exe", "/.apk", ".exe/../../x", ".zip", ".EXE", ""):
            with self.assertRaises(integrity.IntegrityError):
                integrity.candidate_filename(ext)
