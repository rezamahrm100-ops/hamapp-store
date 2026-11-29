"""Actual local Git transaction tests using disposable synthetic metadata."""
import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import prepare_revocation_commit as tx
from test_release_governance import fixture, CERT, DIGEST


@unittest.skipUnless(shutil.which("git"), "real Git required")
class RevocationCommitTests(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.repo = Path(tmp.name)
        self.git("init", "-b", "main")
        self.git("config", "user.name", "Disposable test")
        self.git("config", "user.email", "test@example.invalid")
        self.git("config", "commit.gpgsign", "false")
        catalog, registry, history = fixture()
        docs = {"catalog": catalog, "registry": registry, "history": history}
        for key in ("web_origins", "web_releases"):
            docs[key] = json.loads((ROOT / tx.INPUTS[key]).read_text("utf-8"))
        for key, value in docs.items():
            f = self.repo / tx.INPUTS[key]
            f.parent.mkdir(exist_ok=True)
            f.write_text(json.dumps(value), encoding="utf-8")
        (self.repo / "unrelated.txt").write_text("unchanged", encoding="utf-8")
        self.git("add", ".")
        self.git("commit", "-m", "Synthetic test base")
        self.base = self.git("rev-parse", "main").strip()

    def git(self, *args):
        return subprocess.check_output(["git", "-C", str(self.repo), *args],
                                       stderr=subprocess.STDOUT, text=True)

    def test_exact_two_file_revocation_commit_keeps_main_and_worktree(self):
        original = (self.repo / "catalog/apps.json").read_bytes()
        (self.repo / "unrelated.txt").write_text("local dirty edit", encoding="utf-8")
        self.git("add", "unrelated.txt")
        prior_index = self.git("diff", "--cached")
        result = tx.prepare(self.repo, self.base, signer=CERT)
        self.assertEqual(self.git("rev-parse", "main").strip(), self.base)
        self.assertEqual(self.git("rev-parse", result["review_branch"]).strip(),
                         result["review_commit"])
        self.assertEqual(self.git("rev-parse", result["review_commit"] + "^").strip(), self.base)
        self.assertEqual(set(result["changed_paths"]), set(tx.CHANGED))
        self.assertEqual((self.repo / "catalog/apps.json").read_bytes(), original)
        self.assertEqual(self.git("diff", "--cached"), prior_index)
        self.assertFalse(result["pushed"])
        self.assertFalse(result["public_index_updated"])
        app = json.loads(self.git("show", result["review_commit"] + ":catalog/apps.json"))["apps"][0]
        self.assertIsNone(app["download_url"])

    def test_exact_release_and_wrong_hash(self):
        with self.assertRaises(ValueError):
            tx.prepare(self.repo, self.base, app_id="example", platform="android",
                       version="1.2.3", artifact_sha256="f" * 64)
        result = tx.prepare(self.repo, self.base, app_id="example", platform="android",
                            version="1.2.3", artifact_sha256=DIGEST)
        self.assertTrue(result["local_review_commit_created"])
        self.assertFalse(result["main_modified"])

    def test_stale_base_refuses_without_review_branch(self):
        self.git("commit", "--allow-empty", "-m", "Moved base")
        with self.assertRaisesRegex(ValueError, "stale main"):
            tx.prepare(self.repo, self.base, signer=CERT)
        self.assertEqual(self.git("branch", "--list", "hamapp-revoke-*").strip(), "")

    def test_ref_transaction_rejects_concurrent_main_move(self):
        original = tx.git
        def race(repo, *args, **kwargs):
            if args[0] == "update-ref":
                self.git("commit", "--allow-empty", "-m", "Concurrent main move")
            return original(repo, *args, **kwargs)
        with patch.object(tx, "git", side_effect=race):
            with self.assertRaisesRegex(ValueError, "update-ref"):
                tx.prepare(self.repo, self.base, signer=CERT)
        self.assertEqual(self.git("branch", "--list", "hamapp-revoke-*").strip(), "")

    def test_worktree_cannot_override_trusted_base_metadata(self):
        (self.repo / "catalog/trusted_signers.json").write_text("broken", encoding="utf-8")
        result = tx.prepare(self.repo, self.base, signer=CERT)
        self.assertTrue(result["local_review_commit_created"])
        self.assertEqual((self.repo / "catalog/trusted_signers.json").read_text(), "broken")
