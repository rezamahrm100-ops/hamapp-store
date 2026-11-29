"""Synthetic readback tests; no production origin, APK or signer is certified."""
import hashlib
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch, MagicMock

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import verify_live_fdroid_candidate as live
from test_verify_fdroid_private_stage import IndexV2Tests, FP, DATA


class LiveReadbackTests(unittest.TestCase):
    def setUp(self):
        # Reuse the established signed-index fixture without treating its
        # injected loader as actual crypto verification.
        self.fixture = IndexV2Tests("test_verified_signed_entry_links_exact_version_sha_and_size")
        self.fixture.setUp()
        self.addCleanup(self.fixture.doCleanups)
        self.url = "https://repo.example.org/fdroid/repo/"
        self.config = {"schema_version": 1, "repository": {"url": self.url, "fingerprint": FP}}
        self.cert = "b" * 64
        self.registry = {"schema_version": 1, "publishers": [{
            "app_id": "example", "source_repo": "source-demo", "platform": "android",
            "certificate_sha256": self.cert, "package_id": "ir.hamapp.example"}]}
        self.fetched = []

    def loader(self, filename, fingerprint):
        self.assertEqual(fingerprint, FP)
        self.assertEqual(Path(filename).name, "entry.jar")
        return self.fixture.entry, b"fixture", FP

    def transfer(self, origin, filename, target, maximum, exact=None):
        self.assertEqual(origin, self.url)
        self.fetched.append(filename)
        raw = (self.fixture.repo / filename).read_bytes()
        self.assertLessEqual(len(raw), maximum)
        if exact is not None:
            self.assertEqual(len(raw), exact)
        target.write_bytes(raw)

    def verify(self, **kw):
        result = {"signature_verified": True, "sha256": hashlib.sha256(DATA).hexdigest(),
                  "signer_certificate_sha256": self.cert}
        with patch.object(live.publisher_gate, "verify", return_value=result) as signer:
            answer = live.verify(self.config, self.url, FP, self.fixture.candidate,
                                 self.registry, fetcher=self.transfer, loader=self.loader,
                                 signer_runner=lambda *a, **k: None, **kw)
            signer.assert_called_once()
            return answer

    def test_exact_signed_descriptor_then_binary(self):
        answer = self.verify()
        self.assertEqual(self.fetched, ["entry.jar", "index-v2.json", "demo.apk"])
        self.assertEqual(answer["artifact_sha256"], hashlib.sha256(DATA).hexdigest())
        self.assertFalse(answer["actual_same_origin_https_required"])
        self.assertFalse(answer["actual_upstream_jar_verification_required"])
        self.assertFalse(answer["production_ready"])

    def test_tampered_index_never_requests_apk(self):
        self.fixture.entry["index"]["sha256"] = "a" * 64
        with self.assertRaises(ValueError):
            self.verify()
        self.assertEqual(self.fetched, ["entry.jar", "index-v2.json"])

    def test_tampered_live_binary_rejected_even_same_size(self):
        self.fixture.apk.write_bytes(b"x" * len(DATA))
        with self.assertRaises(ValueError):
            self.verify()

    def test_transport_refuses_redirect_and_oversize_without_output(self):
        with tempfile.TemporaryDirectory() as directory:
            target = Path(directory) / "download"
            for status, headers in [(302, []), (200, [("Content-Length", "999")])]:
                response = MagicMock()
                response.status = status
                response.getheaders.return_value = headers
                response.getheader.return_value = "identity"
                conn = MagicMock()
                conn.getresponse.return_value = response
                with patch.object(live.http.client, "HTTPSConnection", return_value=conn):
                    with self.assertRaises(ValueError):
                        live.fetch(self.url, "entry.jar", target, 10)
                    self.assertFalse(target.exists())

    def test_transport_streams_only_exact_size_and_keeps_existing_file(self):
        with tempfile.TemporaryDirectory() as directory:
            target = Path(directory) / "download"
            response = MagicMock()
            response.status = 200
            response.getheaders.return_value = [("Content-Length", "3")]
            response.getheader.return_value = "identity"
            response.read1.side_effect = [b"abc", b""]
            conn = MagicMock()
            conn.getresponse.return_value = response
            with patch.object(live.http.client, "HTTPSConnection", return_value=conn):
                live.fetch(self.url, "demo.apk", target, 3, exact=3)
                self.assertEqual(target.read_bytes(), b"abc")
                with self.assertRaises(FileExistsError):
                    live.fetch(self.url, "demo.apk", target, 3, exact=3)
                self.assertEqual(target.read_bytes(), b"abc")
