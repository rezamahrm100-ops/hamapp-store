#!/usr/bin/env python3
"""Assemble three same-commit owner previews into one verified test-only ZIP.

No install, release, upload, signer approval or account changes are performed.
Input receipts establish byte integrity, not independently trusted provenance.
"""
import argparse
import hashlib
import json
from pathlib import Path
import zipfile

import build_service_kit as kit
import package_owner_preview as preview

SERVICE = "HamApp-Private-Service-Kit.zip"
NATIVE_METADATA = ("manifest.json", "SHA256SUMS.txt", "README_FA.md",
                   "HamApp-Verify-Preview.cmd")
MAX_NATIVE = 600 * 1024 * 1024


class BundleError(ValueError):
    pass


def regular(path, maximum):
    if path.is_symlink() or not path.is_file() or not 0 < path.stat().st_size <= maximum:
        raise BundleError("missing, linked or oversized input: " + path.name)
    return path


def file_hash(path):
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for data in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(data)
    return digest.hexdigest()


def exact_files(directory, names):
    if directory.is_symlink() or not directory.is_dir():
        raise BundleError("invalid input directory")
    if {p.name for p in directory.iterdir()} != set(names):
        raise BundleError("unexpected or missing input files: " + directory.name)


def native_inputs(directory, platform, source):
    names = preview.PRODUCTS[platform] + NATIVE_METADATA
    exact_files(directory, names)
    for name in names:
        regular(directory / name, MAX_NATIVE if name in preview.PRODUCTS[platform]
                else 1024 * 1024)
    receipt = preview.inspect(directory, platform, source)
    actual = json.loads((directory / "manifest.json").read_text("utf-8"))
    if actual != receipt:
        raise BundleError("native receipt differs from exact source or bytes")
    sums = "".join(row["sha256"] + "  " + row["filename"] + "\n"
                   for row in receipt["build_files"])
    if (directory / "SHA256SUMS.txt").read_text("utf-8") != sums:
        raise BundleError("native checksum list differs from receipt")
    if (directory / "HamApp-Verify-Preview.cmd").read_text("utf-8") != (
            kit.ROOT / "scripts/HamApp-Verify-Preview.cmd").read_text("utf-8"):
        raise BundleError("native verifier differs from checked out source")
    return {platform + "/" + name: directory / name for name in names}


def service_inputs(directory, source):
    exact_files(directory, (SERVICE, "SHA256SUMS.txt"))
    path = regular(directory / SERVICE, kit.KIT_MAX)
    sums = regular(directory / "SHA256SUMS.txt", 1024).read_text("utf-8")
    sha = file_hash(path)
    if sums not in (sha + "  " + SERVICE + "\n",
                    sha + "  dist/owner-preview/service/" + SERVICE + "\n"):
        raise BundleError("service checksum does not match ZIP")
    # Same checked-out source as the producer; compare every entry, not
    # merely a self-reported manifest or a plausible-looking commit string.
    expected = kit.files()
    expected_manifest = {
        "schema_version": 1, "kind": "hamapp-private-quarantine-service-kit",
        "source_sha": source, "production_signed": False, "publisher_approved": False,
        "public_distribution_authorized": False, "deployment_proven": False,
        "files": {p: hashlib.sha256(raw).hexdigest() for p, raw in expected.items()},
    }
    with zipfile.ZipFile(path) as archive:
        members = archive.infolist()
        names = {m.filename for m in members}
        if len(names) != len(members) or names != set(expected) | {"service-kit-manifest.json"}:
            raise BundleError("service kit contains unexpected/duplicate entries")
        for member in members:
            if member.file_size > kit.FILE_MAX:
                raise BundleError("oversized service kit member")
            if member.filename == "service-kit-manifest.json":
                if json.loads(archive.read(member)) != expected_manifest:
                    raise BundleError("service source/manifest differs from accepted checkout")
            elif archive.read(member) != expected[member.filename]:
                raise BundleError("service kit member differs from checked out source")
    return {"service/" + SERVICE: path,
            "service/SHA256SUMS.txt": directory / "SHA256SUMS.txt"}


def assemble(root, output, source):
    if not preview.SOURCE_SHA.fullmatch(source):
        raise BundleError("exact commit SHA required")
    root, output = Path(root), Path(output)
    if root.is_symlink() or not root.is_dir():
        raise BundleError("invalid artifact root")
    if output.exists() or output.is_symlink():
        raise BundleError("refusing to overwrite an existing delivery")
    files = native_inputs(root / "android", "android", source)
    files.update(native_inputs(root / "windows", "windows", source))
    files.update(service_inputs(root / "service", source))
    receipt = {
        "schema_version": 1, "source_commit": source,
        "scope": "non-commercial-owner-test-only",
        "production_signed": False, "public_release_authorized": False,
        "owner_device_tested": False, "deployment_proven": False,
        "files": {name: {"bytes": path.stat().st_size, "sha256": file_hash(path)}
                  for name, path in sorted(files.items())},
    }
    output.parent.mkdir(parents=True, exist_ok=True)
    created = False
    try:
        # Stored binary data keeps assembly streaming and avoids recompressing APK/EXE.
        with zipfile.ZipFile(output, "x", compression=zipfile.ZIP_STORED) as archive:
            created = True
            for name, path in sorted(files.items()):
                archive.write(path, name)
            archive.writestr("delivery-manifest.json", json.dumps(
                receipt, ensure_ascii=False, sort_keys=True, indent=2) + "\n")
        # Confirm actual archive bytes against the pre-copy receipt.
        with zipfile.ZipFile(output) as archive:
            for name, row in receipt["files"].items():
                digest = hashlib.sha256()
                with archive.open(name) as stream:
                    for data in iter(lambda: stream.read(1024 * 1024), b""):
                        digest.update(data)
                if (archive.getinfo(name).file_size != row["bytes"]
                        or digest.hexdigest() != row["sha256"]):
                    raise BundleError("bundle entry changed during assembly")
        return {"source_commit": source, "sha256": file_hash(output),
                "bytes": output.stat().st_size, "scope": receipt["scope"]}
    except BaseException:
        if created:
            output.unlink(missing_ok=True)
        raise


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--source-sha", required=True)
    args = parser.parse_args()
    try:
        result = assemble(args.root, args.output, args.source_sha)
    except (OSError, ValueError, zipfile.BadZipFile) as exc:
        parser.exit(1, "OWNER_BUNDLE_REFUSED: " + str(exc) + "\n")
    print(json.dumps(result, sort_keys=True))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
