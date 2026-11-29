#!/usr/bin/env python3
"""Exact-base Git transaction for a REVIEW branch; no push, merge, or deployment.

Only the existing governance revocation functions can generate the two changed
metadata files. Never read a caller-provided proposed catalogue or trust receipt.
The owner must fetch and independently verify the desired base before running.
"""
import argparse
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile

import release_governance as governance

SHA = re.compile(r"[0-9a-f]{40}\Z")
BASE = "refs/heads/main"
INPUTS = {
    "catalog": "catalog/apps.json",
    "registry": "catalog/trusted_signers.json",
    "history": "catalog/release_history.json",
    "web_origins": "catalog/trusted_web_origins.json",
    "web_releases": "catalog/web_release_history.json",
}
CHANGED = ("catalog/apps.json", "catalog/release_history.json")
MAX_METADATA = 10 * 1024 * 1024


class TransactionError(ValueError):
    pass


def git(repo, *args, data=None, index=None):
    # The explicitly chosen owner-controlled local Git repository is trusted;
    # remove inherited Git-directory/index/object overrides.
    env = {k: v for k, v in os.environ.items()
           if not k.startswith("GIT_")}
    env["GIT_TERMINAL_PROMPT"] = "0"
    env["GIT_NO_REPLACE_OBJECTS"] = "1"
    if index is not None:
        env["GIT_INDEX_FILE"] = str(index)
    proc = subprocess.run(["git", "-C", str(repo), "--no-replace-objects", *args],
                          input=data, capture_output=True, env=env, timeout=60, check=False)
    if proc.returncode != 0:
        raise TransactionError("local Git operation failed: " + args[0])
    if len(proc.stdout) > MAX_METADATA:
        raise TransactionError("Git output exceeds reviewed bound")
    return proc.stdout


def blob_at(repo, base, path):
    raw = git(repo, "ls-tree", base, "--", path).decode("utf-8").strip()
    if not raw.startswith("100644 blob ") or not raw.endswith("\t" + path):
        raise TransactionError("expected exact regular metadata blob: " + path)
    oid = raw.split()[2]
    if not SHA.fullmatch(oid):
        raise TransactionError("unexpected metadata object ID")
    size = int(git(repo, "cat-file", "-s", oid))
    if not 0 < size <= MAX_METADATA:
        raise TransactionError("metadata blob size outside policy")
    return json.loads(git(repo, "cat-file", "blob", oid).decode("utf-8"))


def encode(value):
    return (json.dumps(value, ensure_ascii=False, indent=2, sort_keys=True) + "\n").encode("utf-8")


def prepare(repo, expected_base, *, signer=None, app_id=None, platform=None,
            version=None, artifact_sha256=None):
    if not isinstance(expected_base, str) or not SHA.fullmatch(expected_base):
        raise TransactionError("full independently reviewed main commit SHA required")
    root = Path(repo).resolve(strict=True)
    if not root.is_dir():
        raise TransactionError("local owner Git repository required")
    if git(root, "rev-parse", "--show-object-format").strip() != b"sha1":
        raise TransactionError("only SHA-1 Git repositories supported")
    if git(root, "rev-parse", "--verify", BASE).decode().strip() != expected_base:
        raise TransactionError("stale main base; fetch and review current state")
    state = {key: blob_at(root, expected_base, path) for key, path in INPUTS.items()}
    if signer is not None:
        if any(v is not None for v in (app_id, platform, version, artifact_sha256)):
            raise TransactionError("signer revocation cannot mix release identifiers")
        proposal = governance.revoke_signer(**state, certificate_sha256=signer)
    else:
        if any(v is None for v in (app_id, platform, version, artifact_sha256)):
            raise TransactionError("exact release identity required")
        proposal = governance.revoke(**state, app_id=app_id, platform=platform,
                                     version=version, artifact_sha256=artifact_sha256)
    with tempfile.TemporaryDirectory(prefix="hamapp-revoke-index-") as directory:
        index = Path(directory) / "index"
        git(root, "read-tree", expected_base, index=index)
        for path, key in zip(CHANGED, ("catalog", "history")):
            oid = git(root, "hash-object", "-w", "--stdin",
                      data=encode(proposal[key])).decode().strip()
            if not SHA.fullmatch(oid):
                raise TransactionError("unexpected new Git blob ID")
            git(root, "update-index", "--cacheinfo", "100644", oid, path, index=index)
        tree = git(root, "write-tree", index=index).decode().strip()
        if not SHA.fullmatch(tree):
            raise TransactionError("unexpected new tree")
        commit = git(root, "commit-tree", tree, "-p", expected_base, "-m",
                     "Prepare reviewed HamApp release revocation").decode().strip()
    if not SHA.fullmatch(commit):
        raise TransactionError("unexpected review commit")
    changed = git(root, "diff-tree", "--no-commit-id", "--name-only", "-r",
                  expected_base, commit).decode().splitlines()
    # Revoking an older, already superseded release may only change history.
    if not changed or set(changed) - set(CHANGED) or CHANGED[1] not in changed:
        raise TransactionError("revocation commit unexpectedly changes other paths")
    if (blob_at(root, commit, CHANGED[0]) != proposal["catalog"]
            or blob_at(root, commit, CHANGED[1]) != proposal["history"]):
        raise TransactionError("review commit contents changed")
    ref = "refs/heads/hamapp-revoke-" + commit
    # Compare-and-swap base and new review branch in ONE ref transaction.
    # This never checks out code, modifies main, uses the current index or pushes.
    transaction = ("start\nverify " + BASE + " " + expected_base +
                   "\ncreate " + ref + " " + commit + "\nprepare\ncommit\n").encode("ascii")
    git(root, "update-ref", "--stdin", data=transaction)
    return {
        "schema_version": 1, "base_commit": expected_base, "review_commit": commit,
        "review_branch": ref.removeprefix("refs/heads/"), "changed_paths": changed,
        "governance_audit": proposal["audit"],
        "local_review_commit_created": True,
        "main_modified": False, "pushed": False, "merged": False,
        "github_ruleset_verified": False, "public_index_updated": False,
        "public_distribution_authorized": False, "site_deployed": False,
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", required=True, type=Path)
    parser.add_argument("--expected-base", required=True)
    mode = parser.add_mutually_exclusive_group(required=True)
    mode.add_argument("--revoke-signer")
    mode.add_argument("--revoke-app")
    parser.add_argument("--platform", choices=("android", "windows"))
    parser.add_argument("--version")
    parser.add_argument("--artifact-sha256")
    a = parser.parse_args()
    try:
        result = prepare(a.repo, a.expected_base, signer=a.revoke_signer, app_id=a.revoke_app,
                         platform=a.platform, version=a.version, artifact_sha256=a.artifact_sha256)
    except (OSError, ValueError, TypeError, KeyError, subprocess.TimeoutExpired) as exc:
        parser.exit(1, "LOCAL_REVOCATION_REJECTED: " + str(exc) + "\n")
    print(json.dumps(result, sort_keys=True))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
