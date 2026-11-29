# Owner-local atomic Git revocation review

Use the existing independently reviewed catalogue/history and registry, never
a caller-supplied approval receipt. From an owner-controlled local clone with
Git installed and the desired main base fetched and independently checked:

```text
python scripts/prepare_revocation_commit.py --repo PATH_TO_OWNER_CLONE --expected-base FULL_REVIEWED_MAIN_SHA --revoke-signer CERTIFICATE_SHA256
```

For a single release, use --revoke-app, --platform, --version and
--artifact-sha256 instead. The program reads all five trust metadata files
from the exact commit, generates the existing validated revocation, uses a
temporary Git index, verifies the resulting commit and atomically checks the
main ref while creating a new local review branch. It does not modify the
working tree, owner's staging index, main, remote, public F-Droid index or
website. No approval or GitHub protection is inferred. Inspect the branch
and follow the normal owner-approved GitHub PR route. For actual public
revocation, independently reconcile the signed F-Droid repository, website,
release asset access and deployed trust state. This tool is not a promotion
or publication command.

Tests use an actual disposable Git repository with synthetic metadata;
they prove local atomicity, stale-base and race refusal, no worktree/index
changes, exact release selection, and no authority from dirty local files.
