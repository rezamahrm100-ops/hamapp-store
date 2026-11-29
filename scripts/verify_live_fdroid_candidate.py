#!/usr/bin/env python3
"""Read back an exact Android candidate from an independently pinned public origin.

No public write, signing, approval, installation or deployment. Run with the
owner-reviewed candidate and registry on the existing private review toolchain.
"""
import argparse
import http.client
import json
from pathlib import Path
import re
import ssl
import tempfile
import time
from urllib.parse import urlsplit

import publisher_gate
import release_integrity
import verify_fdroid_private_stage as private
import verify_fdroid_signed_index as public


class LiveCandidateError(ValueError):
    pass


def fetch(origin, filename, target, maximum, exact=None):
    """Bounded same-origin HTTPS GET, no redirects, credentials or encoding."""
    if not isinstance(filename, str) or not re.fullmatch(r"[A-Za-z0-9._+-]{1,200}", filename) or ".." in filename:
        raise LiveCandidateError("unsafe repository filename")
    base = urlsplit(origin)
    if (base.scheme != "https" or not base.hostname or base.port is not None
            or base.username is not None or base.password is not None
            or base.path != "/fdroid/repo/" or base.query or base.fragment):
        raise LiveCandidateError("canonical pinned HTTPS origin required")
    if type(maximum) is not int or maximum < 1 or maximum > release_integrity.MAX_BYTES:
        raise LiveCandidateError("invalid maximum transfer size")
    if exact is not None and (type(exact) is not int or not 1 <= exact <= maximum):
        raise LiveCandidateError("invalid signed transfer size")
    conn = http.client.HTTPSConnection(base.hostname, timeout=20, context=ssl.create_default_context())
    deadline = time.monotonic() + 300
    received = 0
    created = False
    try:
        conn.request("GET", base.path + filename, headers={
            "Accept-Encoding": "identity", "User-Agent": "HamApp-owner-live-review/1"})
        response = conn.getresponse()
        if response.status != 200:
            raise LiveCandidateError("repository response is not HTTP 200; redirects forbidden")
        if response.getheader("Content-Encoding", "identity").lower() != "identity":
            raise LiveCandidateError("unexpected content encoding")
        lengths = [v for k, v in response.getheaders() if k.lower() == "content-length"]
        if len(lengths) > 1:
            raise LiveCandidateError("ambiguous response length")
        if lengths:
            length = lengths[0]
            if not length.isascii() or not length.isdecimal() or len(length) > 12:
                raise LiveCandidateError("invalid response length")
            if not 1 <= int(length) <= maximum or (exact is not None and int(length) != exact):
                raise LiveCandidateError("response length outside approved limit")
        with Path(target).open("xb") as out:
            created = True
            while True:
                if time.monotonic() > deadline:
                    raise LiveCandidateError("transfer deadline exceeded")
                block = response.read1(min(65536, maximum - received + 1))
                if not block:
                    break
                received += len(block)
                if received > maximum or (exact is not None and received > exact):
                    raise LiveCandidateError("response exceeds approved size")
                out.write(block)
        if received < 1 or (exact is not None and received != exact) or (lengths and received != int(lengths[0])):
            raise LiveCandidateError("incomplete response")
    except BaseException:
        if created:
            Path(target).unlink(missing_ok=True)
        raise
    finally:
        conn.close()


def verify(config, expected_url, expected_fingerprint, candidate, registry, *,
           fetcher=None, loader=None, signer_runner=None):
    # Test seams are not exposed by the CLI.
    repo = public.validate_public_repo(config, expected_url, expected_fingerprint)
    publisher = publisher_gate.validate_candidate(candidate, registry)
    manifest = release_integrity.validate_manifest(candidate["release"])
    if manifest["platform"] != "android":
        raise LiveCandidateError("Android candidate required")
    if fetcher is None:
        fetcher = fetch
    with tempfile.TemporaryDirectory(prefix="hamapp-live-readback-") as directory:
        root = Path(directory)
        local = root / "repo"
        local.mkdir(mode=0o700)
        fetcher(repo["url"], "entry.jar", local / "entry.jar", private.MAX_JAR)
        fetcher(repo["url"], "index-v2.json", local / "index-v2.json", private.MAX_INDEX)
        # Only the genuine pinned JAR/index chain may select an APK filename.
        checked_manifest, name, descriptor = private.verified_candidate_descriptor(
            root, repo["fingerprint"], candidate, loader=loader)
        if checked_manifest != manifest or name in ("entry.jar", "index-v2.json"):
            raise LiveCandidateError("signed descriptor differs from candidate")
        apk = local / name
        fetcher(repo["url"], name, apk, manifest["size_bytes"], exact=manifest["size_bytes"])
        verified = private.verify(root, repo["fingerprint"], candidate, loader=loader)
        options = {} if signer_runner is None else {"runner": signer_runner}
        signer = publisher_gate.verify(candidate, registry, apk, **options)
        if (signer.get("signature_verified") is not True
                or signer.get("sha256") != manifest["sha256"]
                or signer.get("signer_certificate_sha256") !=
                publisher_gate.normalize_fingerprint(publisher["certificate_sha256"])
                or verified["index_v2_sha256"] != descriptor["index_v2_sha256"]):
            raise LiveCandidateError("live APK signer or signed descriptor mismatch")
        release_integrity.verify_file(manifest, apk)
        return {
            "schema_version": 1, "action": "live_signed_candidate_readback",
            "repository_url": repo["url"], "repository_fingerprint": repo["fingerprint"],
            "package_id": candidate["package_id"], "version_code": candidate["version_code"],
            "artifact_sha256": manifest["sha256"], "size_bytes": manifest["size_bytes"],
            "signed_entry_sha256": descriptor["signed_entry_sha256"],
            "index_v2_sha256": descriptor["index_v2_sha256"],
            "developer_certificate_sha256": signer["signer_certificate_sha256"],
            "actual_same_origin_https_required": fetcher is fetch,
            "actual_upstream_jar_verification_required": loader is None,
            "actual_native_apk_signature_required": signer_runner is None,
            "owner_publication_approved": False, "public_catalogue_modified": False,
            "device_install_tested": False, "production_ready": False,
        }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for name in ("config", "candidate", "registry"):
        parser.add_argument("--" + name, type=Path, required=True)
    parser.add_argument("--expected-url", required=True)
    parser.add_argument("--expected-fingerprint", required=True)
    args = parser.parse_args()
    try:
        documents = [json.loads(private.load_raw_file(p, 1024 * 1024).decode("utf-8"))
                     for p in (args.config, args.candidate, args.registry)]
        receipt = verify(documents[0], args.expected_url, args.expected_fingerprint,
                         documents[1], documents[2])
    except (OSError, ValueError, TypeError, KeyError, http.client.HTTPException) as exc:
        parser.exit(1, "LIVE_SIGNED_CANDIDATE_REJECTED: " + type(exc).__name__ + "\n")
    print(json.dumps(receipt, sort_keys=True))


if __name__ == "__main__":
    main()
