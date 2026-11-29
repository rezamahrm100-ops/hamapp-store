import json
from pathlib import Path
import subprocess
import sys
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import build_android_catalog as builder


class RepoTests(unittest.TestCase):
    def setUp(self):
        self.ok = {"schema_version": 1, "repository": {
            "url": "https://repo.example.org/fdroid/repo/",
            "fingerprint": "a" * 64
        }}

    def test_empty_unpublished_repo_allowed(self):
        self.assertIsNone(builder.validate_repository({"schema_version": 1, "repository": None}))

    def test_config_normalizes_fingerprint(self):
        self.assertEqual(builder.validate_repository(self.ok)["fingerprint"], "A" * 64)

    def test_requires_exact_pinned_fingerprint(self):
        self.ok["repository"]["fingerprint"] = "a" * 63
        with self.assertRaises(ValueError):
            builder.validate_repository(self.ok)

    def test_no_untrusted_http_scheme(self):
        self.ok["repository"]["url"] = "http://repo.example.org/fdroid/repo/"
        with self.assertRaises(ValueError):
            builder.validate_repository(self.ok)

    def test_no_url_credentials(self):
        self.ok["repository"]["url"] = "https://user:pass@repo.example.org/fdroid/repo/"
        with self.assertRaises(ValueError):
            builder.validate_repository(self.ok)

    def test_no_fragment_or_query(self):
        for suffix in ("?fingerprint=unsafe", "#fragment", "/redirect"):
            with self.subTest(suffix=suffix):
                self.ok["repository"]["url"] = "https://repo.example.org/fdroid/repo/" + suffix
                with self.assertRaises(ValueError):
                    builder.validate_repository(self.ok)

    def test_no_encoded_rewrites(self):
        self.ok["repository"]["url"] = "https://repo.example.org/fdroid/%72epo/"
        with self.assertRaises(ValueError):
            builder.validate_repository(self.ok)

    def test_no_extra_config_fields(self):
        self.ok["repository"]["signer_key"] = "fake"
        with self.assertRaises(ValueError):
            builder.validate_repository(self.ok)

    def test_checked_in_repo_is_disabled(self):
        config = json.loads((ROOT / "catalog/android_repository.json").read_text(encoding="utf-8"))
        self.assertIsNone(builder.validate_repository(config))

    def test_build_from_current_store_fails_closed(self):
        catalog = lambda name: json.loads((ROOT / "catalog" / name).read_text(encoding="utf-8"))
        data, config = builder.build(catalog("apps.json"), catalog("trusted_signers.json"),
                                     catalog("release_history.json"), catalog("android_repository.json"))
        self.assertIsNone(config["repository"])
        self.assertTrue(all(x["status"] == "planned" and x["version"] is None for x in data["apps"]))

    def test_builder_does_not_publish(self):
        result = subprocess.run([sys.executable, str(ROOT / "scripts/build_android_catalog.py")],
                                cwd=ROOT, text=True, capture_output=True, timeout=40)
        self.assertEqual(result.returncode, 0, result.stderr)
        output = json.loads((ROOT / "android/app/src/main/assets/android-catalog.json").read_text("utf-8"))
        self.assertTrue(all(x["status"] == "planned" for x in output["apps"]))

    def test_android_requires_explicit_os_install_permission(self):
        manifest = (ROOT / "android/app/src/main/AndroidManifest.xml").read_text("utf-8")
        self.assertIn('android.permission.REQUEST_INSTALL_PACKAGES', manifest)
        self.assertIn('android:exported="false"', manifest)
        # A manifest-merger removal marker is allowed, never a grant.
        import xml.etree.ElementTree as ET
        android = "{http://schemas.android.com/apk/res/android}"
        tools = "{http://schemas.android.com/tools}"
        for node in ET.fromstring(manifest).findall("uses-permission"):
            if node.get(android + "name") == "android.permission.QUERY_ALL_PACKAGES":
                self.assertEqual(node.get(tools + "node"), "remove")
        self.assertIn('<uses-permission android:name="android.permission.INTERNET"/>', manifest)
        self.assertIn('android:usesCleartextTraffic="false"', manifest)
        policy = json.loads((ROOT / "catalog/android_preview_permission_policy.json").read_text("utf-8"))
        self.assertIn("android.permission.INTERNET", policy["allowed_permissions"])
        self.assertIn("android.permission.REQUEST_INSTALL_PACKAGES", policy["allowed_permissions"])
        self.assertIn("android:exported=\"true\"", manifest)

    def test_installed_update_discovery_is_scoped_local_and_explicit(self):
        import xml.etree.ElementTree as ET
        ns = "{http://schemas.android.com/apk/res/android}"
        manifest = ET.parse(ROOT / "android/app/src/main/AndroidManifest.xml").getroot()
        permissions = {x.get(ns + "name") for x in manifest.findall("uses-permission")
                       if x.get("{http://schemas.android.com/tools}node") != "remove"}
        self.assertNotIn("android.permission.QUERY_ALL_PACKAGES", permissions)
        queries = manifest.findall("queries")
        self.assertEqual(len(queries), 1)
        self.assertEqual(len(list(queries[0])), 1)
        intent = queries[0].find("intent")
        self.assertEqual(intent.find("action").get(ns + "name"), "android.intent.action.MAIN")
        self.assertEqual(intent.find("category").get(ns + "name"), "android.intent.category.LAUNCHER")
        java = ROOT / "android/app/src/main/java/ir/hamapp/store"
        inventory = (java / "InstalledPackageState.java").read_text("utf-8")
        engine = (java / "InternalFdroidStore.java").read_text("utf-8")
        worker = (java / "SignedRepositoryRefresh.java").read_text("utf-8")
        self.assertIn("getInstalledPackages(PackageManager.GET_SIGNING_CERTIFICATES)", inventory)
        self.assertNotIn("java.net", inventory)
        self.assertNotIn("InstalledPackageState.read", worker)
        self.assertIn("scanUpdates(activity, approved)", engine)
        self.assertIn("requireCurrentCandidate", engine)

    def test_opt_in_background_reuses_crypto_and_never_installs(self):
        java = ROOT / "android/app/src/main/java/ir/hamapp/store"
        worker = (java / "SignedRepositoryRefresh.java").read_text("utf-8")
        engine = (java / "InternalFdroidStore.java").read_text("utf-8")
        activity = (java / "MainActivity.java").read_text("utf-8")
        gradle = (ROOT / "android/app/build.gradle").read_text("utf-8")
        self.assertIn("androidx.work:work-runtime:2.12.0", gradle)
        self.assertIn("ExistingPeriodicWorkPolicy.UPDATE", worker)
        self.assertIn("NetworkType.UNMETERED", worker)
        self.assertIn("setRequiresBatteryNotLow(true)", worker)
        self.assertIn("putBoolean(ENABLED, value)", worker)
        self.assertIn("InternalFdroidStore.refreshSubscribed", worker)
        self.assertIn("SignedRepositoryRefresh.openSettings(this)", activity)
        self.assertIn("signedEntry(source, signedJar)", engine)
        self.assertIn("synchronized boolean refreshSubscribed", engine)
        self.assertNotIn("PackageInstaller", worker)
        self.assertNotIn("EmbeddedApkInstaller", worker)

    def test_native_store_uses_upstream_signed_index_and_os_installer(self):
        java = ROOT / "android/app/src/main/java/ir/hamapp/store"
        main = (java / "MainActivity.java").read_text("utf-8")
        engine = (java / "InternalFdroidStore.java").read_text("utf-8")
        installer = (java / "EmbeddedApkInstaller.java").read_text("utf-8")
        self.assertIn("InternalFdroidStore.openPublic(this", main)
        self.assertIn("InternalFdroidStore.openApproved(this, repo)", main)
        self.assertIn("EntryVerifier", engine)
        self.assertIn("shaFile(existing)", engine)
        self.assertIn("PackageInstaller.Session", installer)
        self.assertIn("getPackageArchiveInfo", installer)
        self.assertIn("canRequestPackageInstalls", installer)
        self.assertNotIn("FdroidEngine", main)
        self.assertNotIn("PublicFdroidSearch", main)


if __name__ == "__main__":
    unittest.main()
