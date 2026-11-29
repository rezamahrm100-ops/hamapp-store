"""Same-source owner preview bundle: packaging fixtures, not runtime QA."""
import hashlib
import json
from pathlib import Path
import shutil
import sys
import tempfile
import unittest
import zipfile

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
import build_service_kit as kit
import package_owner_preview as preview
import assemble_owner_delivery as delivery

SHA = "a" * 40


class DeliveryBundleTests(unittest.TestCase):
    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.root = Path(temporary.name) / "inputs"
        self.root.mkdir()
        self.output = self.root.parent / "combined.zip"
        for platform in preview.PRODUCTS:
            target = self.root / platform
            target.mkdir()
            for name in preview.PRODUCTS[platform]:
                path = target / name
                if platform == "android":
                    with zipfile.ZipFile(path, "w") as archive:
                        archive.writestr("AndroidManifest.xml", b"fixture" * 300)
                else:
                    path.write_bytes(b"MZ" + bytes(1500))
            preview.write_delivery(target, platform, SHA)
            shutil.copyfile(kit.ROOT / "scripts/HamApp-Verify-Preview.cmd",
                            target / "HamApp-Verify-Preview.cmd")
        service = self.root / "service"
        service.mkdir()
        kit.build(service / delivery.SERVICE, source_sha=SHA)
        self.service_sums()

    def service_sums(self):
        service = self.root / "service"
        sha = delivery.file_hash(service / delivery.SERVICE)
        (service / "SHA256SUMS.txt").write_text(
            sha + "  " + delivery.SERVICE + "\n", encoding="utf-8")

    def test_exact_three_component_bundle(self):
        receipt = delivery.assemble(self.root, self.output, SHA)
        self.assertEqual(receipt["sha256"], hashlib.sha256(self.output.read_bytes()).hexdigest())
        with zipfile.ZipFile(self.output) as archive:
            manifest = json.loads(archive.read("delivery-manifest.json"))
            self.assertEqual(manifest["source_commit"], SHA)
            self.assertFalse(manifest["production_signed"])
            self.assertFalse(manifest["public_release_authorized"])
            self.assertFalse(manifest["owner_device_tested"])
            for name, row in manifest["files"].items():
                self.assertEqual(hashlib.sha256(archive.read(name)).hexdigest(), row["sha256"])
        with self.assertRaises(delivery.BundleError):
            delivery.assemble(self.root, self.output, SHA)

    def test_refuse_mixed_commit_and_tampered_native_file(self):
        with self.assertRaises(delivery.BundleError):
            delivery.assemble(self.root, self.output, "b" * 40)
        path = self.root / "windows" / preview.PRODUCTS["windows"][0]
        path.write_bytes(path.read_bytes() + b"changed")
        with self.assertRaises(delivery.BundleError):
            delivery.assemble(self.root, self.output, SHA)
        self.assertFalse(self.output.exists())

    def test_refuse_service_from_other_source_even_with_matching_checksum(self):
        path = self.root / "service" / delivery.SERVICE
        path.unlink()
        kit.build(path, source_sha="b" * 40)
        self.service_sums()
        with self.assertRaises(delivery.BundleError):
            delivery.assemble(self.root, self.output, SHA)
        self.assertFalse(self.output.exists())

    def test_refuse_unknown_payload(self):
        (self.root / "android" / "unknown.exe").write_bytes(b"fixture")
        with self.assertRaises(delivery.BundleError):
            delivery.assemble(self.root, self.output, SHA)


if __name__ == "__main__":
    unittest.main()
