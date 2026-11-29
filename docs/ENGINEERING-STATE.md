# HamApp — engineering state and evidence ledger

## OWNER SCOPE OVERRIDE — 2026-11-29

HamApp is a **non-commercial software distribution and management system**.
The owner explicitly excludes a commercial marketplace, payments, checkout,
billing, subscriptions for purchase, commissions and monetization. These
are NOT acceptance gaps and must not be added. Retain free software catalogues,
trusted publisher identities, private submissions, review/promotion/revocation,
native Android and Windows lifecycle, RTL web/PWA, owner configuration,
security and installable delivery. Full engineering closure of that scope
remains mandatory; owner signing keys, real publisher approval, public
release and physical-device acceptance remain separate gates.

## 2026-11-29 SOURCE CHECKPOINT — PR #105–#107

- PR #105 reviewed head 8bd816bc95ba6745625cd40cb7acd05280a4b52b:
  all 10 PR workflows passed, including 46262041380 emulator and 46262041364
  official F-Droid real install/upgrade. Merged 291d1c9c285ded899330744a12f9c2b2536e53b4.
  Scoped Android package visibility, signer-aware explicit local update
  discovery; non-visible apps may be omitted. No inventory upload.
- PR #106 reviewed head 301cee541f990b58f785f7d929ae06096adfcf0f:
  all 5 PR workflows passed. Merged c00a85c955f5466afc459ae18581868fa3fab390.
  Quarantine basename independent provenance, versioned APK staging and
  serialized private workspace signing/audit. Main 8 triggered workflows
  passed, including signed index drill 46262914925 and owner QA 46262914899.
- PR #107 reviewed head 77e6cf469b4ca39d35abdc7490af4eb81eda0954:
  all 4 PR workflows passed, including five actual local Git transaction tests
  in 46262848492. Merged 5ebfbb771fe24aa6d362324e9765f2912c9c1c6e.
  Revocation review branch only; no main push, public index or asset revocation.
- Proposed single-slot private APK resume across ordinary process restarts:
  fresh signed metadata before resume and again before committing install,
  full APK hash/signature validation, exact range, explicit user action,
  cancellation/clear and lazy 24-hour expiration. Cache may be reclaimed by
  Android; no durable background download or automatic installation.
  Pending exact-head tests. Official database/diff/download integration and
  actual independently approved publication remain open.

## 2026-11-29 SOURCE CHECKPOINT — PR #103 and #104

- PR #103 reviewed head `fc8b5615fc05eccee8aaf2c357e4633b220fd4fd` all 10
  PR workflows succeeded; merged main `32aaa988b13474729eef2211279c0c93aa177b8a`.
  Main integrated owner bundle run 46260157976, artifact 15309721437.
  Postmerge signed-index drill 46260157992 and real two-version upgrade
  46260157966 both succeeded on attempt 2. First attempts failed on Maven
  429 and emulator UI evidence respectively; not suppressed.
- PR #104 reviewed head `268b311091a9a34cfd95e4ee77c2ca100b9393de` all 5
  PR workflows succeeded, separate CodeQL changed-code gate passed (zero
  new alerts after hardening). Merged `488b5dda069304962d8faeec63189c5213c4ace4`.
  Added authenticated account probe and own-submission status using pinned TLS,
  real token rotation/revocation, bounded metadata and constant artifact names.
  Main rebuild/acceptance is distinct from PR results.
- Proposed next batch: local installed-package version/signer discovery across
  pinned signed sources, explicit update UI, revalidation before installation.
  Uses native Android package manager with scoped launcher visibility and
  existing upstream F-Droid signature verifier. Initial broad inventory permission
  failed the existing privacy guards and was removed; non-visible apps may be
  omitted. No background inventory collection, inventory upload, automatic
  installation or public approval. Pending tests.
  This does NOT replace the outstanding upstream Room/delta/downloader migration.

## 2026-11-29 PROPOSED engineering batch (NOT yet accepted)
Base main: `437188cefd5add933832b2389b086bb24f135105`. The existing Android installer now proposes bounded in-action HTTPS range retry, exact range/length and complete signed SHA verification, cancellation and trust rechecks, with a native range-policy test. It does not provide persisted cross-session downloads, trusted mirrors, SQL/delta or full client parity. Existing previews were not retained (no release assets); rebuild from accepted main. Proposed owner delivery assembler checks Android, Windows and service artifacts against the same source commit, exact file checksums and service-kit source bytes, then packages a single test-only ZIP. Unit packaging fixtures are not real build or install evidence. No production publication, installation or new test success is claimed. Verify PR checks and immutable main before accepting.


## 2026-11-08 SOURCE ACCEPTANCE — PR #98 + PR #99: UNIFIED PRIVATE PUBLISHER RESEARCH / SIGNING LAYER

The accepted trusted-`main` source at this checkpoint is `a7d2cd46064a900051f3171985c60a831513bc20`
(from merged [PR #99](https://github.com/rezamahrm100-ops/hamapp-store/pull/99)).
Earlier [PR #98](https://github.com/rezamahrm100-ops/hamapp-store/pull/98) was squash-merged
at `c79ac98979ec7bdc4da813570e922b9a5a18def0`.

**PR #98:** One private release-review pipeline:
`owner_verified_release_pipeline.py` consumes a real owner-only
`review_requested` quarantine ID, not an arbitrary publisher assertion.
It takes an exclusive advisory lock shared with hold/reject transitions,
runs the existing pinned publisher identity/history checks and
`fdroid_bridge.stage` (real APK signature + aapt + gh verified producer
provenance + archive + fresh ClamAV + upstream F-Droid signed index), then
re-hashes exact source bytes, re-verifies quarantine events and writes a
private owner-only 0700/0600 audit receipt. If a post-stage audit fails,
owner signer workspace is fail-closed/locked.
**No publication, approval, GitHub catalogue commit or owner device install.**
PR head `042e32b37f50f9121c66910646d7b654831c44d0`:
- Hosted CI Linux+Windows https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42517111617 SUCCESS,
  including synthetic conflict/replay/tamper cases.
- CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42517111605 SUCCESS, no new changed-code alerts.
- Source security https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42517111587 SUCCESS.
Mocked unit signatures were not production evidence.

**PR #99:** Optional rootless one-shot `owner-review` Docker Compose
profile, built from the same checkout as the existing live TLS
`publisher-intake`. Upstream Debian fdroidserver, Android apksigner/aapt,
ClamAV/freshclam, GitHub CLI; owner-local separate signing workspace bind,
same private quarantine named volume, non-root UID 10001, read-only root,
no published listener, explicit `--profile owner-review` only.
Fixed 0600/private ClamAV DB path + persistent owner-private GH_CONFIG_DIR.
One-click Windows setup builds **both** images but starts only
`publisher-intake`; new owner profile is opt-in and cannot silently
sign, review or publish. Same no-secret owner kit ZIP includes both
Docker definitions, exact owner review scripts/docs and the existing
Windows/Android configuration assets.
Reviewed PR head `49c164797752ab53390cc5abe05f7b0e4e82a4d4`:
- Hosted Linux/Windows CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42518337286 SUCCESS.
- CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42518337507 SUCCESS, no new changed-code alerts.
- Source supply chain https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42518337398 SUCCESS.
- Real hosted Docker review-image toolchain + default TLS intake and
  native Android/Windows preview builder https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42518337364 SUCCESS.
  The two OCI images were built and the tool commands were located in
  a real isolated container. The real private publisher key/AV scan of
  approved production binaries was NOT exercised.
A previous intermediate PR run `42517997684` failed due owner bind
UID mismatch; this was fixed by restricted UID 10001 ownership only on
an ephemeral hosted test folder; it was not bypassed via chmod 777.

**Post-merge main validation** on exact source SHA `a7d2cd46064a900051f3171985c60a831513bc20`:
- https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42518597264 triple owner preview (includes both Docker images).
- https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42518597279 CI.
- https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42518597228 CodeQL.
- https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42518597266 source security.
- https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42518597269 owner Windows trusted-main QA.
- https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42518597282 read-only owner runner handshake.
- https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42518597244 reproducible build evidence.
- https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42518597229 static storefront.
Their immutable run identities are recorded here. **Inspect actual run
conclusions** before marking main PASS; pending runs do not count as green.

**PRODUCTION VERDICT: PARTIAL.** Nothing has been installed on the owner
device or publicly released; the registry of independently approved
publishers and signed APK/Authenticode identities remains empty; production
signer key custody/backups, live independently pinned F-Droid repo/HTTPS
origin, published/approved binaries, protected GitHub reviewer
enforcement, physical device acceptance and downstream release promotion
are NOT VERIFIED. A real approved signer cannot be inferred from a CI
image or synthetic test key. Issue #31 remains open (branch ruleset
creation unavailable with current connector). The complete native
F-Droid database/delta, mirrors/resume, full background update lifecycle
and approved app distribution also remain incomplete.


## 2026-11-08 ACCEPTED PR #97 — OFFICIAL ANDROIDX WORKMANAGER SIGNED REPOSITORY REFRESH

**Source merge SHA:** `6c774d63f6014d6268b40083b8bd28f98f927504` (trusted `main`) from
[PR #97](https://github.com/rezamahrm100-ops/hamapp-store/pull/97),
reviewed PR head `95e7fb42a0785b9daa710170dafa4e25d7aa254c`.
All **11/11 PR-head hosted workflow runs SUCCESS**, including real Android 35
instrumented verification. CodeQL: **No new alerts in code changed by this PR**.
Exact PR-head evidence:
- Native Android emulator **5/5 instrumentation tests PASS**, opt-in/out
  durable WorkManager unique periodic work and F-Droid signer trust:
  https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42499887461
- Native Android APK/manifest `aapt` exact permission policy, lint, archive:
  https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42499887428
- Android+Windows+private Docker ZIP build:
  https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42499887447
- Real two-version Android upgrade/downgrade/signer guard:
  https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42499887433
- Official F-Droid signed-repository live fixture install/update:
  https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42499887500
- Official F-Droid client checks: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42499887492
- ClamAV binary scan: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42499887458
- Windows installed EXE lifecycle and trusted test signer:
  https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42499887425
- CI: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42499887452
- CodeQL: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42499887449
- Supply chain: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42499887440

**What changed:** pinned Google stable `androidx.work:work-runtime:2.12.0`.
An opt-in RTL in-app control for daily/mannual signed catalogue verification,
not silent updates; a 24-hour unique periodic WorkManager task with unmetered
connection/battery-not-low constraints, owner explicit manual check, cancellation
and private success status. It reads the existing six independently pinned
F-Droid subscriptions, reuses the **same** upstream `entry.jar`
certificate check, exact SHA256/index size and signed timestamp anti-rollback
receipt and atomic private cache as foreground. Trust removal is serialized
with active verification. No new package installer, APK downloads, background
installation, unmanaged publisher identity or real account credentials.
The real merged Android manifest required exactly four additional AndroidX
permissions (ACCESS_NETWORK_STATE, WAKE_LOCK, RECEIVE_BOOT_COMPLETED,
FOREGROUND_SERVICE); these were observed via aapt and added to a bounded
allowlist only after the gate first failed.

**Post-merge trusted-main verification** on immutable source SHA
`6c774d63f6014d6268b40083b8bd28f98f927504` was automatically triggered:
- Main 3-artifact build https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527150
- Native Android instrumented emulator https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527118
- Real signed-source client https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527129
- Isolated signed-index https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527123
- Two-version Android https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527157
- Native Android preview https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527151
- Windows owner QA https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527155
- Read-only owner runner https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527191
- Source supply chain https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527164
- CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527187
- CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527153
- ClamAV https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527198
- Native Windows EXE lifecycle https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527197
- Official F-Droid https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527163
- Reproducible evidence https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527193
- Static storefront https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42500527135
These links record the runs, **not claims of success while in progress**;
check GitHub's terminal conclusion before marking main accepted.

ENGINEERING VERDICT STILL **PARTIAL**:
WorkManager now checks and retains signed *catalogue metadata*; it
**does not** supply full upstream F-Droid repo SQL/delta synchronization,
mirror selection, resumable APK transfers, installed-app update notifications,
background APK upgrades, complete repo moderation/release manager or all
upstream features. Real developer signing certificates, independently approved
publisher identities, live signed repo/origin, protected release promotion,
physical-owner-device install/upgrade and payment are NOT_VERIFIED/NOT_RUN.
No production installation, deployment or signing keys were used.
See docs/ANDROID-SIGNED-BACKGROUND-2026-11-08.md.


## 2026-11-08 PR #96 ACCEPTED — STRICT V2 EMULATOR UI RECOVERY

The PR #95 merged source `4250f4b78cc8bf882aef197f8731c322154564c5`
passed its actual signed F-Droid integration and native instrumented repo tests,
but post-merge Android debug upgrade run
https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757277
failed at `ValueError: HamApp title not rendered on emulator` after
the OS-level v1->v2 and bad-signer/downgrade protections had passed.
Do **not** mark that old run PASS or hide the regression.

PR #96 https://github.com/rezamahrm100-ops/hamapp-store/pull/96 was created to fix that
verified failure, reviewed exact head SHA `9b3132fb0fb3602069c45263d9162c848e30d137`, and squash
merged as **trusted main source SHA `5ccace2230d6776d5bccab5026f558df9634a9bc`**. The test now
dismisses Android 35 keyguard/overlay, relaunches the actually-installed
v2 activity for a maximum of five attempts, deletes stale UI dumps before
each attempt, captures both top and scrolled views and requires the original
STRICT `check_android_emulator_ui.py` title, public source availability,
unapproved-app disabled-install assertions. It still fails if no attempt passes.
No signature, downgrade, corruption, user confirmation or producer trust checks
were removed or bypassed. The second snapshot is archived for diagnosis.

All five reviewed PR-head workflows were SUCCESS:
- Actual v1->v2 Android emulator/negative guard/strict UI acceptance:
  https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42498258673
- Real disposable F-Droid signed-index drill:
  https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42498258679
- Hosted Linux/Windows CI: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42498258667
- CodeQL (no new security alerts):
  https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42498258653
- Hosted supply chain: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42498258656

New trusted-main validation was automatically triggered at `5ccace2230d6776d5bccab5026f558df9634a9bc`:
- Android v1->v2 strict emulator run
  https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42498533013
- Hosted CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42498533172
- CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42498532947
- Owner read-only Windows QA https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42498533101
- Owner runner handshake https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42498532986
- Supply chain https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42498532966
- Reproducible evidence https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42498532953
- Static website https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42498532972

Run URLs are immutable identities, NOT claims that ongoing jobs succeeded;
inspect actual conclusion before claiming all main checks PASS.
Engineering verdict remains **PARTIAL**, because complete upstream F-Droid
download/database/update/mirror functionality, production signing,
publisher review/promotion and physical owner-device acceptance are unfinished.
No production publishing, device installation, real accounts or secrets
were used in this repair.


## 2026-11-08 ACCEPTED PR #95: multi-pinned repositories and verified offline read-only catalogue

Merged PR: https://github.com/rezamahrm100-ops/hamapp-store/pull/95 ; exact reviewed head `2a9cef78a9042e990b4a067caeafe72467fa510b`;
exact merged **source SHA** `4250f4b78cc8bf882aef197f8731c322154564c5`. All **10 PR-head workflows succeeded**;
the GitHub Advanced Security CodeQL check reported **"No new alerts in code
changed by this pull request"**. Native emulator run
https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497086808 **PASS**, including four Android 35 instrumented
tests; log shows "Starting 4 tests", "Finished 4 tests", then
`NATIVE_SIGNED_REPOSITORY_LIFECYCLE_INSTRUMENTED_PASS`.
Real test workflows: Android two-version install/upgrade
https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497086648 PASS, F-Droid official-client signed-repo v1/v2
https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497086685 PASS, owner-preview APK/EXE/service
https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497086655 PASS, CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497086712
PASS, CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497086657 PASS, ClamAV
https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497086679 PASS, supply chain
https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497086677 PASS.

**Implementation accepted in source:** one native Android UI managing six separately
HTTPS+fingerprint-pinned personal F-Droid repos; no in-place publisher key
substitution; safe legacy single-repo migration; independent cryptographic
index JAR verification and per-origin/per-signer SHA256+size+signed-timestamp
private cache; blocked signed index rollback/equivocation; atomic index
replacement; strictly read-only offline catalogue; revocation-of-repo-trust
checks before and after APK download; OS-confirmed installation online only.

**Main post-merge workflow evidence on source SHA `4250f4b78cc8bf882aef197f8731c322154564c5`**:
- CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757335
- CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757301
- Owner Windows QA https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757282
- Runner read-only handshake https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757344
- Hosted supply chain https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757332
- Static website (not app release) https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757297
- Reproducible evidence https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757410
- Native three-artifact build https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757288
- Native Android emulator with instrumented tests https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757312
- F-Droid isolated signing https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757308
- Actual signed-v1/v2 official F-Droid client https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757323
- Two-version Android app upgrade https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757277
- Official client intent https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757331
- ClamAV https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757279
- Android preview https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757336
These links are immutable run identifiers. **Check live GitHub conclusion for
each**; an in-progress link is not evidence of terminal success.

Main owner test artifacts from run https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42497757288:
- `HamApp-Android-Owner-Test-APK`, ID `13623967256`;
- `HamApp-Windows-Owner-Test-EXE-Setup`, ID `13624202618`;
- `HamApp-Private-Service-Ready-To-Configure`, ID `13623942201`.
These are unsigned/debug, ephemeral artifacts; NOT production signed releases.

**Verdict: ENGINEERING PARTIAL, NOT PRODUCTION RELEASE.** Full upstream
F-Droid database/delta index, download mirror/resume, automatic background
update policies and complete OS installer lifecycle feature parity are not
integrated. Private publisher backend is quarantine-only; independently
verified publisher identity, legal policy, source-to-signed binary attestations
for real applications, malware review, atomic catalog promotion, moderated
multi-publisher web portal and payments remain unaccepted or unfinished.
Stable offline owner repo signing key/backup, Authenticode certificate and
physical-device two-version owner acceptance are **NOT_RUN**.
This pass adds no real accounts, signing keys or deployment to owner devices.


## 2026-11-08 ANDROID MULTI-REPO + OFFLINE ACCEPTANCE PENDING

Engineering branch `feature/fdroid-multirepo-offline-catalogue-20261108` extends the existing embedded signed-index engine: up to six pinned personal repos, no silent signer replacement, safe migration of one-repo settings, per-identity atomic verified-index cache, and offline read-only browse with all APK install actions disabled. Actual Android instrumentation added to hosted emulator smoke to test registration, migration, malformed identities and offline fail-closed behavior. This is a candidate implementation **not yet proven on GitHub Actions**. The previous merged PR #94 and its exact 10 successful workflows remain accepted unchanged; this is a new separate review batch, not a retroactive modification of earlier acceptance. Full F-Droid downloader/database/background update parity and publisher promotion remain outstanding. See docs/ANDROID-SIGNED-MULTIREPO-2026-11-08.md.


## VERIFIED ONE-PASS ENGINE INTEGRATION — 2026-11-08 (MAIN)

The latest accepted **source** is trusted main
`a88b25279444282ed4033314fe078c417e44ee31`, from merged PR #94
https://github.com/rezamahrm100-ops/hamapp-store/pull/94.
Previous "PENDING CI" text below is HISTORICAL only.

Security remediation merged: private caller-generated 64-character tokens
passed via length-bounded stdin (no backend/launcher cleartext token stdout),
Windows DPAPI protection, private token lifecycle, owner-only 0600 atomic
test-file creation and explicit TLS 1.2+ client verification. Final PR check
Github Advanced Security CodeQL: SUCCESS, "No new alerts in code changed by
this pull request"; Python SARIF diagnostic result count 0.
PR checks (same reviewed head `9d3aba49ed21fa4905fcc3da3d744e82d2a4422c`):
CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495118138 SUCCESS;
CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495118228 SUCCESS;
Android emulator https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495118164 SUCCESS;
Windows hosted installer and Authenticode fixtures https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495118130 SUCCESS;
owner-ready APK/EXE/service ZIP https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495118158 SUCCESS;
supply-chain scan https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495118140 SUCCESS.

Trusted-main acceptance runs on **exact** `a88b25279444282ed4033314fe078c417e44ee31`:
| Validation | Run | Actual verdict |
| --- | --- | --- |
| Hosted CI Linux + Windows | https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495368406 | PASS |
| CodeQL Python + JS | https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495368477 | PASS |
| Hosted source supply chain | https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495368484 | PASS |
| Android 35 emulator UI smoke | https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495368672 | PASS |
| Hosted Windows exe and isolated installer lifecycle, test signing | https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495368558 | PASS |
| Owner installable native previews + private service | https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495368603 | PASS |
| Owner Windows trusted-main QA, read-only | https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495368511 | PASS |
| Owner runner read-only registration | https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495368642 | PASS |
| Reproducible evidence | https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495368581 | PASS |
| Public static website (not distributable approved binaries) | https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/42495368471 | PASS |

Real artifacts from main run `42495368603`, not synthetic names:
- `HamApp-Android-Owner-Test-APK`, artifact ID `13622769289`.
- `HamApp-Windows-Owner-Test-EXE-Setup`, artifact ID `13622993413`.
- `HamApp-Private-Service-Ready-To-Configure`, artifact ID `13623396198`.
All three were unexpired at inspection; these are preview/reconfiguration
outputs and not production-signed product releases.

ENGINEERING VERDICT = **PARTIAL**. WinGet official advanced families and
exact-ID package actions are integrated; Android uses official F-Droid signed
index verifier plus Android PackageInstaller, **not the complete full F-Droid
client** (offline multi-source store, mirror/download manager and automated
background policies absent). Private Docker TLS intake handles quarantine
and tokens, **not** full identity verification, publication, moderation,
audited public promotion or payment. No approved stable production signers,
private signing-key backups, signed live F-Droid index, independently verified
product assets, approved production web origins or owner physical-device
two-version production install/update acceptance. Production deployment and
real account setup NOT_RUN. No fake PASS from green preview checks.

Next engineering batch: unify the remaining F-Droid lifecycle and trusted
publisher review/promotion pipeline without duplicating OSS engines; then
perform real source-to-signed-repository, authenticated submission and
version/install/update/revocation tests using isolated signed fixtures.
External owner-only signer/keys/device consent remain genuine gates.
See docs/NEXT-EXECUTION.md.


## 2026-11-08 ENGINE-WIDE INTEGRATION WORK (PENDING CI)

A new one-PR batch adds one reusable WinGet full-family typed command adapter
and native advanced window, while preserving the verified exact-ID install flow;
one private Docker-packaged backend wrapping the existing TLS quarantine,
source and token lifecycle; Windows first-run owner setup; and no-secret backend
ZIP attached to the same Android/Windows preview pipeline. Once CI succeeds,
record exact feature/main SHAs and evidence. Do not mark production publisher
approval, full F-Droid client feature parity, stable signing keys or owner device
checks PASS merely because this code builds.

## 2026-11-08 IMPLEMENTATION OVERRIDE — embedded store, PR #92

Source implementation: embedded F-Droid signed index verifier and Android OS
PackageInstaller in HamApp; legacy external F-Droid client handoff removed.
`minSdk=28`, `compileSdk=36`, target SDK remains 35. The native Windows WinGet
UI and PWA remain unchanged. This is engineering source pending exact CI/emulator
and main release verification; do not claim real user-device installation or
production-signed release from a DEBUG APK. Existing retrospective milestones
below are historic, not the current state. Production F-Droid signing identity,
owner-released APK/EXE and publisher registrations remain external blockers.


## Effective next-run objective (2026-11-02): integrated engineering closure

The project owner has replaced the incremental microfix/status-report mission with **one coordinated effort to close every technically actionable workstream**. The mandatory contract is [docs/ONE-RUN-TECHNICAL-CLOSURE.md](ONE-RUN-TECHNICAL-CLOSURE.md); root AGENTS.md and both NEXT-EXECUTION.md files link to it. Agents must inventory gaps, execute implementation and real checks across Android/Windows/PWA/publisher/security/release pipelines, integrate reviewable PRs where possible, and record a strict PASS/PARTIAL engineering verdict.

This policy **does not mark any remaining feature as implemented** and **does not authorize invented signatures, persistent production keys in public CI, private project publication or unattended owner-device changes**. Real owner/external prerequisites remain explicit blockers after the corresponding technical tooling is completed.


Checkpoint: 2026-11-02. Always query live GitHub before trusting this snapshot.

Repository: https://github.com/rezamahrm100-ops/hamapp-store
Default branch: main; public code only, existing proprietary app repositories stay private.

## Last inspected feature commits
- PR #12: https://github.com/rezamahrm100-ops/hamapp-store/pull/12 — merged to main SHA `81effa33d2ace1c537a3de792816cf901d549272`. Release history/revoked certificate/anti-rollback precheck added to F-Droid staging; no live binary published.
- PR #13: https://github.com/rezamahrm100-ops/hamapp-store/pull/13 — merged to main SHA `8ca141f25fed22f053b1d2940ca47e97ebf1ead2`. Public binary downloads require matching approved historical release and pinned publisher. Existing catalogue remains entirely planned.
- PRIOR PR #11: `ba61a72d6383eacbde6310524b82b8ea536a32ca`; agent handoff, CI artifacts and PWA provenance.

## Confirmed check runs on PR #12
- PR CI Linux/Windows: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41479750814 — success.
- PR CodeQL: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41479750912 — success.
- After merge: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41479970518 — owner Windows QA success; plus CI, Pages, PWA evidence and CodeQL successful for that merged SHA.

## Confirmed checks on PR #13 before merge
- PR CI Linux/Windows: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41480594525 — success.
- PR CodeQL: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41480594353 — success.
- Main at `8ca141f2...` started runs:
  - CI: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41480826636
  - Owner Windows QA: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41480826520
  - Pages: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41480826697
  - Static PWA attestation: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41480826823
  - CodeQL: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41480826720
  These run IDs are immutable evidence links, but recheck their terminal status on every continuation.

## Implemented (engineering)
- Persian RTL static PWA with search/platform filters and planned catalogue.
- GitHub Pages, CI hosted Linux/Windows, CodeQL, Dependabot, owner-only trusted main Windows runner, artifact evidence/attestation for static PWA.
- Owner-pinned offline publisher verification via Android apksigner/aapt or Windows Authenticode; failure-closed when registry has no owner-approved signers.
- Offline fdroidserver staging adapter, no deployment/keys.
- `catalog/release_history.json` review-only history schema; pre-publish versionCode/SemVer monotonicity, replay, signer revocation, source/package/signature continuity.
- `scripts/release_review.py` offline plan; no automatic owner approval or publication.
- `scripts/validate_catalog.py` prevents unapproved binary download buttons by cross-checking trusted signer and newest approved history. CI/Pages builds fail on invalid records.
- CODEOWNERS assigns owner review responsibility; it does not enforce branch protection without a configured ruleset.

## NOT accepted: remaining production gates
- Real approved trusted publisher fingerprints (registry empty).
- Actual independent source-to-binary provenance and release signing attestations for each Android/Windows product.
- Persistent offline F-Droid repo signing key, backup, signed published index, trust fingerprint.
- Real signed APK / Authenticode installer validation against independently approved identities.
- Android native branded client, Windows native installer/updater, safe version migration, backend publisher portal.
- Real device install/update between two consecutive signed versions, malformed/rollback/recovery tests.
- Web release verified-deployment origin policy and privacy/permission review.
- Payment/multi-publisher commercial marketplace.
- No real installable package download listed: all entries remain planned.

## Commands for independent confirmation
    gh repo view rezamahrm100-ops/hamapp-store
    gh api repos/rezamahrm100-ops/hamapp-store/commits/main --jq .sha
    gh run list -R rezamahrm100-ops/hamapp-store --limit 20
    gh pr list -R rezamahrm100-ops/hamapp-store
    python -m unittest discover -s tests -v
    python scripts/build_site.py
    python scripts/build_evidence.py --output dist/evidence

## Safety
Self-hosted Windows only on reviewed main; no public PR head code. No secrets/keys in GitHub. GitHub PWA build attestation is not an APK signature. Approved history is user-controlled metadata, not itself cryptographic proof of a release. No fake publisher entries, URLs or signatures.

See NEXT-EXECUTION.md for next integrated work. After every merge record new SHA and complete workflow outcomes.

## New Windows native client preview tranche (2026-11-02)
- Added native Python Tkinter GUI, read-only validated embedded catalogue, bounded winget install/upgrade/show invocation, negative tests, and Windows-hosted PyInstaller build in `.github/workflows/windows-client-preview.yml`.
- All WinGet mappings remain empty: not yet able to install real apps. No signed EXE or owner real desktop UI acceptance.
- **This is an implementation checkpoint, not evidence that GitHub checks succeeded.** Inspect the live PR and action result before accepting.

## Accepted native Windows preview checkpoint (2026-11-02)

- Feature PR #15: https://github.com/rezamahrm100-ops/hamapp-store/pull/15 — merged as main SHA `d420ee6a3a93ec15bad9fec09154c4e5e2f46742`.
- Preview EXE creation on PR branch: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41484276962 — success, artifact `hamapp-windows-unsigned-preview` (short-lived). Hosted Linux/Windows CI: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41484276824 — success; CodeQL: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41484276916 — success.
- After merge to main: hosted CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41484700017 — success; owner Windows runner QA https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41484700131 — success; CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41484700103 — success; Pages https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41484700659 — success; static PWA evidence https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41484699954 — success; Windows preview EXE workflow https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41484699926 — success, artifact `hamapp-windows-unsigned-preview` observed (expires after 3 days).
- Implemented: native Tkinter Persian GUI; validated offline catalogue snapshot; strict reviewed source-to-winget mapping schema; interactive, fixed-id + source winget install/upgrade/show command construction; no shell injection or silent elevation; PyInstaller preview EXE produced on hosted Windows.
- Not implemented/accepted: code-signed EXE, installer acceptance on interactive owner's PC, independently verified real winget package publisher mapping, actual install/upgrades, persistent signed release, native Android APK client. Production signer registry, release history and winget mapping remain EMPTY; all app install buttons are DISABLED.
- This is a preview engineering milestone, not proof of a production-ready Windows app store or binary-equivalence guarantee.

## In-progress Android native preview (2026-11-02)
- Added native Android Java UI; review-only Android catalogue snapshot generator, F-Droid repo URI validator, runtime signed-repo fingerprint gate and GitHub-hosted Gradle APK build workflow.
- **Unverified until GitHub Android workflow and actual APK artifact complete.** Do not claim signed production build, emulator acceptance, installer operation or real package installation.
- No F-Droid private signing key or approved Android publisher was created. Existing trust registry/history stay empty. Android app cannot install anything in this condition.

## Android emulator smoke check — in progress
- New workflow `.github/workflows/android-emulator-smoke.yml` runs Android 35 x86_64 on GitHub-hosted Ubuntu using the upstream ReactiveCircus emulator runner (Apache 2.0). Installs a Debug APK, launches native UI, checks Arabic-script title and F-Droid button disabled, archives an accessibility dump and screenshot.
- At checkpoint the workflow is **not yet accepted**: inspect actual run's conclusion, artifact and SHA. This is distinct from production signed F-Droid install/update QA.

## Acceptance checkpoint — native Android app and hosted emulator (2026-11-02)

**Implemented and validated:**
- PR #17 https://github.com/rezamahrm100-ops/hamapp-store/pull/17 merged SHA `4688fb18294a1e05ec3f3cf357c6a456a84009fb`.
- Native RTL Java Android UI, offline approved catalogue snapshot generator, strict F-Droid repo fingerprint URI policy, no package install permissions; GitHub-hosted AGP 8.13.0 / Gradle 8.13 debug APK built via upstream tools.
- Hosted debug APK build: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41487326775 — success; artifact `hamapp-android-debug-preview`; ephemeral debug key is not production signer.
- Source PR tests https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41487326902 and CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41487326756 — success.
- PR #18 https://github.com/rezamahrm100-ops/hamapp-store/pull/18 merged SHA `56fe430abab33d4c4a843296778ed39c480e860e`. Hosted emulator smoke: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41488084733 — success; Android 35 emulator installed debug APK, launched native UI, found Persian title/planned status and **disabled F-Droid button**, and saved screenshot + accessibility hierarchy artifact `hamapp-android-emulator-evidence`. PR CI and CodeQL passed: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41488084564 and https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41488084433.
- On `main` after PR #18, independently check https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41488539802 (emulator smoke), https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41488540097 (owner Windows), https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41488540082 (CI), https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41488539973 (CodeQL), Pages and build evidence. These might have been running while this documentation was authored.

**Still unaccepted / not done:** Android production APK release key or production signature, a stable independently approved F-Droid repository/index signing key + secure backup, live signed repository subscription/install/update, verified source provenance and publisher registration, any publicly listed genuine Android app, real two-version device installation and rollback, fully embedded F-Droid client fork, and public signed release download. Signer/release/repo registries remain empty; no installation enabled.

**Private-project intake:** authorized GitHub metadata inspection found private Android/Windows projects with some QA/pre-release APK/EXE artifacts. Do not list their identities/contents in this public repository or automatically treat QA builds as approved products. Next must perform independent signer and release readiness verification privately before any publishing.

## Native binary build provenance checkpoint (2026-11-02)
- Added first-party actions/attest@v4 for Android debug APK and unsigned Windows EXE, followed by independent gh attestation verify pinned to actual producing workflow, main ref, full source SHA and hosted runner. Review-only digest receipt is generated and short-lived.
- This is NOT proof of run success until inspected after main merge: verify actual build, attestation, independent verification and receipt artifacts on both workflows. No production signed release or real app download is authorized.

## Accepted native GitHub build provenance (2026-11-02)
- PR #20 merged main SHA 5429ee5d259b138c7478a5c15b226c4b995c1d5b.
- Android debug APK build + signed provenance + independent gh CLI verification: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41491331966 — success, artifact hamapp-android-debug-provenance.
- Windows unsigned EXE build + signed provenance + independent gh CLI verification: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41491331958 — success, artifact hamapp-windows-unsigned-provenance.
- Additional main checks: CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41491331877; CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41491331997; trusted owner Windows QA https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41491331983; Pages https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41491331975 — all success.
- These attest only GitHub build provenance. Android APK remains debug-signed; Windows EXE unsigned; no approved publisher/repository identities or production installs.
- New fdroidserver signed-index v2 checker requires independently approved URL/fingerprint; its unit tests use injected synthetic responses. **Do not mistake green CI for live signed-index acceptance**. No production index is configured.

## Final acceptance of 2026-11-02 build provenance and F-Droid preflight
- PR #20 merged SHA 5429ee5d259b138c7478a5c15b226c4b995c1d5b. Real Android debug APK attestation and cryptographic gh attestation verify: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41491331966 (success; provenance receipt artifact). Real unsigned Windows EXE attestation/gh verify: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41491331958 (success; receipt). Main CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41491331877, CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41491331997 and owner Windows QA https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41491331983 also success.
- PR #21 merged SHA 0da534fd3e658ed2398a031b71da43043e76a4df. New fdroidserver.index.download_repo_index_v2 preflight rejects missing/unpinned URL or fingerprint and never falls back to unverified metadata. Negative/contract tests use mock upstream response; **not a live F-Droid index signature verification**. CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41492388988, CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41492389009, owner Windows https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41492389209, Pages https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41492389297 and PWA evidence https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41492389233 all success.
- Remaining absolute production blockers: owner-reviewed release key and developer certificate identities, persistent F-Droid repo key plus independent offline backup, signed v2 index actually deployed, first approved app with verified build-origin/OS signature, Android real two-version install/update, signed Windows EXE and real install/update. Download and install controls remain disabled.

## In-progress real signed-index F-Droid integration drill
- PR introduces hosted-main Ubuntu workflow with actual fdroidserver init/update on HamApp Android debug APK, local-only HTTP signed index-v2 verification, tampered-index and wrong-fingerprint rejection. Uses disposable signing key, never production key, no deployment or installation.
- Status NOT ACCEPTED until actual GitHub run succeeds and review-only receipt artifact is confirmed. Official library integration is tested in the workflow, separate from mocked preflight unit tests. No production repository is configured.

## In-progress two-debug-version Android emulator upgrade (2026-11-02)
- New hosted GitHub Actions smoke tests real Android 35 install versionCode=1, upgrade versionCode=2 with same temporary debug signer, default downgrade refusal and native safe UI after upgrade. Requires actual run success + evidence artifact for acceptance.
- No real publisher-approved app, signed F-Droid client subscription, stable production release signing or owner-device update acceptance. See docs/ANDROID-TWO-VERSION-SMOKE.md.

## Android negative-install acceptance extension (implementation, not yet accepted)
- Branch `feature/android-package-rejection-qa-20261102` adds wrong-signer APK and deliberately truncated APK rejection on real hosted Android 35 emulator after successful v1→v2 debug upgrade and default downgrade refusal. It verifies v2 remains installed after each denied update and does not upload test keys/APKs.
- **Do not call accepted until the actual branch CI, CodeQL, and emulator run all succeed and are inspected.** Neither this test nor the previous ephemeral signed-index drill is production signing or real owner-device acceptance.


## 2026-11-02 unified acceptance ledger — PRs #27, #28 and #29
- **Android upgrade acceptance**: PR #27 merged as `df47991144c4a226fe76552cadbf351b1bc7c197`; real hosted Android 35 debug v1→v2 installation/upgrade, default downgrade rejection, safe Persian UI and artifact. PR emulator https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41498803142; merged main emulator https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41504126166 — SUCCESS.
- **Android negative-package acceptance**: PR #28 merged as `1a5e43a4e59d1ce17966c83d6042eb78127fe681`; real hosted Android emulator denies a separately re-signed APK and truncated APK, preserving v2. PR emulator https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41504576824 (SUCCESS, artifact `hamapp-android-debug-two-version-upgrade-evidence`); PR CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41504576692 and CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41504576810 — SUCCESS. On merged main: CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505157829, owner Windows https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505157704, CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505158010 and Android emulator https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505157772 — SUCCESS.
- **Immutable web launch gating**: PR #29 merged as `eb08797a42fdde5cfacd0f6542ee0100d02bb680`; requires separately registered HTTPS origin and newest owner-reviewed SHA-versioned web deployment record before a web release launch button passes static catalogue CI. PR CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505384878; CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505384980; hosted Windows EXE https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505385179; hosted Android APK https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505384967 — all SUCCESS. Main SHA latest at this checkpoint `eb08797a42fdde5cfacd0f6542ee0100d02bb680` had successful CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505611808 and PWA build evidence https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505612012; other main workflows were still running and MUST be checked at continuation.
- Previous actual signed F-Droid v2 disposable-index drill on main SHA `41e7b852dce83259f0cff7044b261a20b177f07b`: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41497810315 — SUCCESS, safe evidence artifact `hamapp-ephemeral-fdroid-signed-index-evidence`. This is upstream fdroidserver validation under **ephemeral CI signing**, not persistent production trust.
- All public registries for publisher, F-Droid repo and web origin remain empty/null; no production signing keys, approved real releases, production download links, real owner-device updates, public signed index or true F-Droid client subscription. The source code guards are valuable but are not the missing genuine identities and independent acceptance.
- Stable next-chat entry point: root `NEXT-EXECUTION.md` -> `docs/NEXT-EXECUTION.md`. Read root AGENTS.md and always inspect actual live GitHub before changing any acceptance status.


### Final live recheck of PR #29 merged main
All seven main checks for `eb08797a42fdde5cfacd0f6542ee0100d02bb680` now completed **SUCCESS**: CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505611808; CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505612155; owner Windows QA https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505612176; Android preview https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505612008; Windows EXE preview https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505612132; Pages https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505611948; reproducible PWA evidence https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41505612012. These are validated source/debug/unsigned preview checks, NOT real production publisher release acceptance.

## Integrated PWA/Windows/provenance code tranche — verification pending
- Feature branch `feature/integrated-technical-closure-20261102` implements a planned-only PWA offline snapshot and live catalogue non-cache policy; WinGet background execution with exit-code reporting (not actual installed-version readback); actual GitHub signed provenance verifier; and a combined OS signature + attestation review-only gate.
- This is a **code implementation checkpoint only** until actual hosted checks succeed and branch merges. Synthetic unit receipts never authorize publication. See `docs/INTEGRATED-GAP-MATRIX.md` for full remaining work; owner signers/repos/approvals remain unregistered.

## Isolated F-Droid key-custody tooling (implementation pending real CI)
- Proposed offline owner-only command creates and verifies a no-overwrite 0600 keystore backup on a separate mounted filesystem, refuses symlinks/checkout paths, and does not expose material to public GitHub. POSIX dummy fixture tests do NOT prove real owner keys are backed up, physically offline or restorable. Check actual PR workflow and merge SHA.

## Windows package installed-state gate (implementation awaiting CI)
- New independent WinGet export JSON readback checks exact approved package ID and installed version before/after interactive WinGet; rejects downgrades, ambiguity and mismatch; user-visible UI no longer equates exit=0 to installed package confirmation. Source tests use synthetic Windows package inventory. No actual approved software has been installed, no Authenticode production signer is registered, and no owner desktop changes were attempted.

## Real Chromium PWA acceptance implementation (CI pending)
- New independent hosted workflow runs a genuine headless Chromium against validated built site, tests app detail interactions, search/filter, service-worker offline reload and that offline mode cannot advertise unapproved downloads. An actual successful run/screenshot is required before claiming acceptance; browser/device/signed production release remain unverified.

## Accepted integrated 2026-11-02 engineering sequence and final merge
Read [ENGINEERING-CLOSURE-2026-11-02.md](ENGINEERING-CLOSURE-2026-11-02.md) for immutable PR #33–#37 SHAs, all successful feature workflows and explicit outstanding gaps. Final feature PR #37 merged `8a76c419e581506d395e9eb6e016425d9afa2ca1`. Source CI https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41513411248 ; CodeQL https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41513410815 ; trusted-main Windows https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41513410898 ; Pages https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41513410791 ; PWA evidence https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41513410837 ; **real Chromium offline acceptance** https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41513410860 — all completed SUCCESS on this exact SHA. No claim of genuine production app, live F-Droid repository signing or physical owner-device installs. **Engineering PARTIAL; production NOT accepted**.

## Release governance + upstream source security integration (implementation, acceptance pending)
- Implemented proposal-only atomic release and signer revocation with safe unpublishing/revocation state and canonical before/after hash audit; no direct repo writes. Fixes per-app **platform-specific** independent signer registration. Adds real upstream pinned Trivy hosted public-source vulnerability/secret/config scan and a CycloneDX source SBOM. Tests synthetic release records only. Status NOT accepted until actual hosted CI/CodeQL/Trivy workflow results and post-merge checks inspected. Production source/artifact malware, publisher approval, branch ruleset and live F-Droid/Windows device acceptance remain unsatisfied.

## Android real APK manifest permission gate (pending PR acceptance)
- A GitHub-hosted APK build workflow now invokes official Android SDK `aapt` on actual debug APK bytes; validates exact package/version and a fail-closed reviewed permissions allowlist. Uploads a safe short-lived digest/permissions-only receipt, not a key. Source tests mock aapt only and are not sufficient to claim real acceptance; check actual Android preview workflow after merge. This does NOT establish production malware or developer signer identity.

## Hosted mobile Chromium accessibility gate (implementation, acceptance pending)
- New actual 390x844 Chromium mobile context with pinned axe tests for A/AA serious/critical, dark/light/native-dialog modes, keyboard Escape and horizontal overflow; NOT full WCAG certification. Check real PR and main workflow acceptance before marking success.

## Second integrated engineering execution: accepted merges and live QA reconciliation
- Six PRs #39/#40/#41/#5/#6/#4 merged. Source of exact SHAs, feature-branch CI/CodeQL/Trivy/Android aapt/Chromium axe and Pages evidence: `docs/ENGINEERING-CLOSURE-2026-11-02-RUN2.md`. Main checkout-v7 merge `86b47e7839c4c63f722da448ebdee1f3fcda163c` requires exact terminal confirmation of 12 workflows; do not interpret pending as pass. Actual owner Windows runner 2.338.2 is above upstream checkout Node24 requirement 2.327.1. Public signers, release history, F-Droid repository and trusted web origins still empty/null; production readiness rejected.

## Real binary intake and archive security (source checkpoint pending CI)
- New actual APK archive CRC/path/symlink/ZIP-bomb/duplicate checks integrated into native Android preview, with bounded JSON receipt, plus local owner-only cross-check of approved signer, source attestation, Android aapt permission policy and unmodified binary SHA. This is review-only; no actual production publisher verified, no malware/behavior scanner run, no release activated. Read `docs/REAL-BINARY-INTAKE.md` and verify live Actions before claiming acceptance.

## Real Pages HTTPS deployment parity (2026-11-03; acceptance pending)
- Source HTML/CSS/JS/manifest/catalogue bytes are validated against real CA/hostname-authenticated HTTPS public Pages after deploy; read-only PR preflight and post-main receipt. No publisher origin approval, no signing or private binary access. Verify exact live workflow success before calling parity accepted.

## Actual fresh ClamAV candidate binary screening (2026-11-03)
- Native first-party debug APK is scanned on GitHub-hosted Ubuntu with ClamAV after database refresh, fail-closed on missing/stale DB, detections, errors or artifact mutation. Owner local intake requires same hash. Real production third-party APK/EXE and sandbox/behavior review remain unverified; confirm workflow evidence before marking accepted.

## Actual 2026-11-03 cross-platform engineering closure evidence
- All #43, #44, #45 merged with exact SHAs and successful hosted test evidence in `docs/ENGINEERING-CLOSURE-2026-11-03.md`. Main `e11f32ae3773e7b5488545230a1e96e27ed8dae4`: CI #41524412272, CodeQL #41524412221, Trivy #41524412229, ClamAV actual APK #41524412228, Android native APK #41524412154, trusted owner Windows QA #41524412199, public Pages actual HTTPS parity #41524412528 and reproducible evidence #41524412190 all completed SUCCESS. Still engineering PARTIAL and production NOT ACCEPTED due real app signing, review, protected-branch and device/repository gates.

## Owner-local private publisher quarantined intake (implementation awaiting checks)
- Proposed 0700 POSIX owner-owned vault, 0600 per-submission bytes, exact source/declaration hash/size, binary structure validation, untrusted claimed publisher labels, explicit non-approving review event chain and no public GitHub upload. `owner_candidate_intake.py` can verify only locally review-requested bytes via full signer, producer attestation, aapt/ClamAV. No authenticated account, remote upload service, encrypted private cloud, production signer or publisher authorization introduced. Check exact PR CI/CodeQL and post-merge SHA.

## F-Droid private staged-release preflight anti-bypass (2026-11-03, acceptance pending)
- Source now requires genuine GitHub SLSA producer signature, independently registered APK developer certificate, actual aapt permissions, archive and fresh antivirus, and secure owner-only POSIX workspace before `fdroid update`; it verifies bytes before/after. The signer-only legacy direct staging pathway is removed. This is engineering code to be checked by actual CI and CodeQL; no real production-approved app, repository key, official F-Droid client subscription or public release has been provisioned.

## Signed index-v2 private repository integrity (implementation pending exact Actions checks)
- Independent official fdroidserver JAR verification validates private repo signer fingerprint and signed index-v2 file hash/size, with package/versionCode/versionName/APK hash/size presence. `fdroid_bridge` fails closed and locks private workspace if generated signed metadata fails checks. Disposable hosted CI exercise intended, not proof of owner-signed live HTTPS origin or client update. See `docs/FDROID-LOCAL-SIGNED-INDEX-ACCEPTANCE.md`.

## Exact latest 2026-11-03 private publisher/F-Droid integration acceptance
- Three merged PRs #47/#48/#49 implement private owner-local POSIX quarantine, no-bypass producer+APK+ClamAV preflight to F-Droid, and **real upstream** signed local index-v2 verifier with exact APK hash/version/size and blocking workspace marker for unsafe updates. Details/feature Actions in `docs/ENGINEERING-CLOSURE-2026-11-03-RUN4.md`. Main `562d4cd808a73e11a139ab52f5ee4adbe50ef107`: CI #41587826520, CodeQL #41587826638, Trivy #41587826484, F-Droid real signed test #41587826636, Pages #41587826597, reproducible build #41587826480 all SUCCESS; self-hosted Windows #41587826538 still QUEUED, not accepted. Public trust roots/release records empty. Full engineering PARTIAL and production NOT READY.

## Real integrated release and publisher engineering #51–#53 (2026-11-03)
- Canonical exact SHA/test evidence/gaps: [ENGINEERING-CLOSURE-2026-11-03-RUN5.md](ENGINEERING-CLOSURE-2026-11-03-RUN5.md). PR #51 merged `e789a5bfc68aab903d293bdb8397a032344f083c`: local owner-only POSIX loopback authenticated upload, exact stream bytes and quotas; actual hosted Linux/Windows CI, CodeQL and Trivy **SUCCESS**. Not a hosted remote publisher portal.
- PR #52 merged `77040243f0308d14d0aef81bf8edffceaf4d6912`: two genuinely built debug APK versions in one disposable signed F-Droid repo; immutable local signed-index and actual downloadable APK file content binding; hosted real F-Droid job #41590743075 and full CI/CodeQL/Trivy **SUCCESS**.
- PR #53 merged `1340cea7c8ea43d877e0d77bfde1a80763d4c0b2`: actual temporary signer independent-volume backup, deletion, restore and second real signed-index continuity; hosted F-Droid #41591434665, CI #41591434701, CodeQL #41591434688 and Trivy #41591434666 **SUCCESS**.
- Post-merge workflow results for #53 must be rechecked: main CI #41591651390, CodeQL #41591651346, Trivy #41591651371, real F-Droid #41591651418, Pages #41591651348, evidence #41591651399 initially IN PROGRESS, owner Windows #41591651364 QUEUED. Prior #52 main hosted suite all SUCCESS but owner Windows queued.
- Still engineering PARTIAL and production NOT APPROVED: owner production F-Droid key + disconnected backup and approved public origin, official client real app update, registered publisher signatures/approved private release, remote authenticated publisher service, Windows signed installer and consented device QA, enforce GitHub ruleset #31. No public binary links activated.

**Reverified exact main #53:** CI #41591651390, CodeQL #41591651346, Trivy #41591651371, real disposable F-Droid #41591651418, Pages #41591651348 and reproducible evidence #41591651399 have now all completed **SUCCESS** on main `1340cea7...`; owner Windows QA #41591651364 remains QUEUED and not accepted. Documentation PR will require a new SHA and fresh checks.

## Latest native Android F-Droid official client acceptance (2026-11-03 RUN6)
- Accepted PR #55 main `30f863579e290bffa78f4ffe59726605296f30d6`; full source/run evidence in [ENGINEERING-CLOSURE-2026-11-03-RUN6.md](ENGINEERING-CLOSURE-2026-11-03-RUN6.md). Actual downloaded OFFICIAL F-Droid APK verified against detached GPG and native APK signer pin, installed in hosted Android 35 emulator; real explicit `fdroidrepos://` handler opened official package; process survived. The official app's Android 35 UIAutomator hierarchy returned null root; `UI_DUMP_VERIFIED=false` recorded, **not an accessibility pass**. No repository subscribed, no F-Droid app downloaded/updated.
- All eleven workflows from this accepted main SHA **SUCCESS** (CI, CodeQL, Trivy, Android native/emulator/debug two-version, signed-index, official F-Droid intent, ClamAV, Pages and reproducible evidence). Owner Windows QA #41595556568 was **QUEUED**, not accepted.
- PR #56 proposed real native Windows Authenticode with temporary hosted keys, signer mismatch, unsigned and tamper tests, no production certificate. It is NOT ACCEPTED until the exact hosted Windows EXE job succeeds; see live PR and logs. Owner production signer, publisher backend, real official-client signed repo update, physical-device approvals and main branch ruleset remain gaps. Full engineering PARTIAL and production NOT READY.

## Real signed Windows PE/Authenticode acceptance (RUN7 2026-11-03)
- PR #56 merged as `2cd503aa0247f73de960137ca45a4c85b21edf61` (final PR head `ade1023699698e8bebc8e73d480b20290dfae94b`); canonical exact source and remaining gaps: [RUN7 ledger](ENGINEERING-CLOSURE-2026-11-03-RUN7.md). Actual Windows-produced PyInstaller EXE remains unsigned preview; separate Ubuntu-hosted real `osslsigncode` signatures with 2 independent disposable CA→code-signing leaves checked exact SHA256, trusted root, unsigned/wrong signer/modified signed PE negatives. Real hosted run #41611354053 **SUCCESS**, together with CI #41611354129, CodeQL #41611354054, Trivy #41611354138 **SUCCESS**.
- Main `2cd503aa...`: six hosted CI/CodeQL/Trivy/Windows preview+portable Authenticode/reproducible evidence/Pages runs **SUCCESS** (#41611654912, #41611654779, #41611654746, #41611655045, #41611654770, #41611655148); trusted owner Windows #41611654981 **QUEUED**, NOT success. Native Windows OS trust/real CA/owner installer **NOT** tested and prior native cert-store hangs are real failures.
- Overall engineering PARTIAL / production NOT APPROVED. Still real F-Droid official-client signed repo subscription/install/update, authentic publisher and tenant service, approved production signing keys and HTTPS repo, real Windows installer/winget/devices and enforceable main ruleset issue #31. No public download authorization.

## RUN8 accepted major source integration (2026-11-03)
- PR #59 actual verified-CA/leaf-pin TLS1.2+ private remote publisher upload server/client and real hosted OpenSSL TLS socket/tenant/quarantine negative tests merged `33a18fcbe713cea5416bdd6f8b1f28ef12129b42`; no public server or real developer legal identities. PR #60 correct native F-Droid repository custom URI host preservation merged `c437292514504114f8852ebb49d0bb21c596ee32`, all eight exact hosted Android native/emulator/official F-Droid/ClamAV/CI/CodeQL/Trivy checks SUCCESS. PR #61 hosted **real unsigned NSIS per-user installer** actual v1 install, v2 installer-version upgrade, older downgrade rejection, exact EXE SHA256, actual uninstaller and HKCU/file cleanup, real other PE signature checks merged `c53f6f1403d5836882238a980003a4f517e4fdfc` (real workflow #41615744172 SUCCESS); six main hosted checks SUCCESS (CI #41616063504, CodeQL #41616063086, Trivy #41616063099, Pages #41616062959, reproducible #41616062998, Windows preview+NSIS #41616063102). Trusted owner Windows #41616063011 QUEUED, not accepted.
- PR #62 adds disposable upstream real signed F-Droid repo and official Android-client network request integration. No success claim until exact Android hosted job PASS; no official-client persistent subscription, app install or update yet. See `docs/ENGINEERING-CLOSURE-2026-11-03-RUN8.md`.
- Engineering PARTIAL; production NOT APPROVED. Remote publisher identity/MFA/deployment, production repo/signing keys/live HTTPS, approved Windows installer/WinGet/different app v2, actual owner devices and branch ruleset issue #31 remain outstanding. Public signer/package registries and product download links remain empty by design.

## RUN9 accepted software integration, 2026-11-03
- Three new merged real engineering PRs: publisher private live credential add/rotate/revoke and immediate running HTTPS rejection #64 SHA `69cffd6753a8391ac5d9dcfdea5eccf30c172503` (real TLS + CI/CodeQL/Trivy PASS); official genuine F-Droid APK accesses same-key signed v1 and v2 test repository over actual ephemeral HTTPS on hosted Android emulator #62 SHA `9c2c14ba1b5270657ff0ac9250dcdb3e45233dfc` (#41622191773 PASS); real distinct v1 and separately compiled v2 GUI native Win EXE upgraded with actual unsigned NSIS installer/denied downgrade/actual uninstall #65 SHA `e8bb47027087d63bd0f9cb467011b393dbd7a98b` (#41623081767 PASS). [Full RUN9 evidence](ENGINEERING-CLOSURE-2026-11-03-RUN9.md).
- Latest observed main `e8bb47027087d63bd0f9cb467011b393dbd7a98b`: six applicable hosted workflows CI/CodeQL/Trivy/NSIS/Pages/reproducibility SUCCESS; private owner Windows QA #41623437229 QUEUED, NOT accepted. Main protection/rulesets absent, Issue #31 open.
- PR #66 native F-Droid SQLite persistence proof is **candidate** pending its actual emulator + exact source test acceptance, not yet a merged gate. Official F-Droid in-client package install/v2 update, actual publisher identity/MFA, production Authenticode/MSIX/WinGet signer, real app release/physical device owner consent and GitHub admin branch ruleset remain genuine unfinished. Overall engineering PARTIAL / production NOT APPROVED.

## RUN10 accepted official native Android repository and bounded Windows Authenticode experiment
- PR #66 accepted, real main merge `69afc50039cbc0e649309a51e8c224b32d87674c`; last feature Android emulator #41641634305 and postmerge main #41642708651 SUCCESS: actual official F-Droid UI add confirmed, real signed v1/v2 indexes served/requested over disposable HTTPS, read-only official native SQLite durable repo host readback, receipt reconciled to true DB proof. Not in-client package installation/upgrade and NOT persisted repository signer pin.
- PR #68 initial hosted Windows positive trust test #41642192393 FAILED/TIMED OUT after disposable PFX generation during CurrentUser certificate-store work; only independent unsigned real Windows EXE+portable signature+NSIS install tests passed. Revised PR #68 attempts **native OS fail-closed rejection of untrusted ephemeral signers without modifying OS stores**; status PENDING exact latest green. Never mark native trusted CA/production signer accepted from this test.
- Full ledger `docs/ENGINEERING-CLOSURE-2026-11-03-RUN10.md`. Remaining: F-Droid in-client app install/v2 upgrade and certificate proof; real publisher verified identity/MFA and human moderation, genuine release promotion/revocation; Windows signed production/WinGet/MSIX native trusted chain, owner QA; GitHub main protected branch Issue #31 admin; legitimate production repository key/offline backup/HTTPS/real developer/physical-device consent. Product still PARTIAL, public binaries disabled.

## RUN11 accepted native Windows signer observations, not production trust
- Real hosted Windows native test PR #68 merged as `97e33b34f4db2e44280570072d93c25cc6c8e679`; exact-head Windows job #41644875439 and CI/CodeQL/supply-chain SUCCESS. Official SDK signed two genuinely different test PE files with independent disposable leaf cert identities; Windows native Authenticode returned pinned signer metadata but `UnknownError` for both (NOT `Valid`); negative unsigned/tampered refused; no Windows certificate store writes. This **does not** prove Windows positive trusted production Authenticode nor actual owner machine installation. Scope, failures, and next actions in [RUN11 ledger](ENGINEERING-CLOSURE-2026-11-03-RUN11.md).
- Previous RUN10 official signed F-Droid client repo host SQLite verification remains accepted. Actual in-client app install/v2 upgrade, F-Droid stored signer cert pin, publisher verified identity/approval, production Windows signer, protected main Issue #31, and owner external credentials/physical consent remain outstanding. Overall PARTIAL / no public binaries.

## RUN12 native F-Droid signed-index signer persisted in real SQLite
- PR #71 exact-head hosted Android #41646828386 and CI/CodeQL/Trivy SUCCESS, merged `892e75d1032c4791f3a241736d1bd2650109dfd5`. The official real F-Droid app's SQLite `CoreRepository` actual stored certificate hex DER bytes SHA256 match independently verified throwaway signed repository certificate. The parser is strict on table schema, address, unique row, certificate length, malformed hex, wrong cert, DB integrity, private DB lifetime and no raw upload. This is **additional native cryptographic proof**, not installer or owner production signer acceptance.
- PR #72 is actively testing the genuine in-client APK v1 install/v2 update and independent Android PM byte/signer readback. Its feature checks/real Android verdict MUST be checked before merge or acceptance. Owner Windows self-hosted QA queued, main ruleset Issue #31 absent; real publisher identity, code signing and public release remain owner-only gates. [RUN12 details](ENGINEERING-CLOSURE-2026-11-03-RUN12.md).

## RUN13 independent F-Droid Add-consent gate accepted, in-client app install still open
- PR #75 accepted on final feature head with CI #41655629657, CodeQL #41655629684, source scan #41655630875, actual official upstream client signed v1/v2 index/native CoreRepository signer #41655629539 SUCCESS. Squash merged main `11e70a5633b308a97b71ecebea66b596f55655b4`. A premature generic UI tap that previously pre-consumed Add-repository consent was fixed; no generic system permissions or synthetic DB acceptance. Current postmerge main F-Droid Android #41656844438 must be rechecked.
- Actual in-client install/upgrade PR #72 has real postconsent Android #41654899145 failure: app details Install coordinate input was dispatched, but version 1 was not present in Android PM. Latest branch captures safe immediate screenshot, exact test APK GET count and boolean internal error signals; actual #41656738400 pending at this snapshot. Engineering PARTIAL; production/owner approvals, trusted Win code signing, real publisher MFA, protected main Issue #31 and physical device consent remain open. [RUN13](ENGINEERING-CLOSURE-2026-11-03-RUN13.md).

## RUN14 verified native Windows custom-root CA and exact Android sideload blocker (2026-11-03)
- ACCEPTED: real Windows 2022 custom-root disposable test PR #77, feature #41660197319 Windows actual OS and NSIS, #41660197171 CI, #41660197582 CodeQL, #41660197276 supply-chain PASS, main merged `34d4d0f06be5b6171bd8a39241fa78e708e34374`. Native in-memory .NET X509Chain validates two independent properly issued code-signing leaf certificates with own test root and rejects other root. OS native Get-AuthenticodeSignature still `UnknownError`, trusted production signer verification FALSE. No owner device or secrets.
- OPEN: PR #72 actual F-Droid in-client APK installation. Real #41659125811 observed true v1 signed APK GET then actual Android system unknown-source F-Droid permission dialog, and no installed version. Latest #41661386351 candidates true on-screen user-style source-specific settings permission in hosted emulator only, verified UI switch state, not hidden shell grant; full native install/update result pending. Do not bypass real OS trust on owner devices. Other publisher verification/production cert/main branch ruleset Issue #31 remain unapproved. [RUN14 evidence](ENGINEERING-CLOSURE-2026-11-03-RUN14.md).

## RUN15 first true F-Droid official in-client APK version 1 accepted as intermediate proof
- Hosted Android #41661386351 legitimately invoked official F-Droid app to download v1 APK and install it through native OS user-visible source permission. Independently checked actual Android PM version 1, exact source APK installed bytes SHA256 and matching developer signer. Overall workflow FAILURE because v2 index *add-repository preview* GET was not durable saved-repository update; native UI displayed Open and installed version stayed 1. Do not claim completed v1→v2 install/upgrade.
- Current PR #72 head `b71cc6fe79b0c530bf0f12af29a58cd441f47c8e` uses actual official F-Droid saved repository Details/Check for updates accessible UI and real post-click index network observation before version2 Update and native PM readback. Hosted CI #41688262861, CodeQL #41688262831, source supply-chain #41688262938 SUCCESS. Real Android #41688263014 unverified/in progress at checkpoint. Production owner signer/public release not permitted. Other engineering and owner gates recorded in RUN15 ledger; overall PARTIAL.

## Owner-installable previews delivered (2026-11-03): actual builds, NOT all engineering closed
- PR #80 merged `4213d05f76a46417db135e487a4c7246d2dd3aba`; exact main native Android+Windows build #41696010045 SUCCESS, with downloadable test APK, portable EXE and actual per-user NSIS install setup, README_FA, SHA256 manifest and short-lived GitHub artifact files. Actual APK SHA256 `75d37f7da4377f3c12e8291d050de16a7a4705ca9d8892f28c53fb4c799bfed8`; unsigned Win EXE SHA256 `0e86962cdaded1fc8a08b8676bb5c0f3e4d78da62d85381c22eccfc7867b8a97`; unsigned Win Setup SHA256 `2be171bcd40537cedf19c42097fe4fc5d30114ad82666df3c9e0940117e086b2`. #41696010370 CI, #41696010035 CodeQL, #41696010205 Trivy, #41696010036 Pages and #41696010141 reproducible evidence SUCCESS. Owner Windows #41696010226 QUEUED, not accepted.
- This is **installable code/test artifact delivery** only. User intentionally owns real installation/functional tests; no user-device evidence, production signature, publisher registration, public download activation or full product closure. F-Droid in-client v2 upgrade PR #72 is still OPEN/unaccepted and not a preview delivery blocker. See [OWNER INSTALL HANDOFF](OWNER-INSTALL-TEST-HANDOFF-2026-11-03.md). Overall engineering still PARTIAL, public production releases blocked by missing genuine trust identities and remaining development scope.

## 2026-11-04 proposed UI/backend integration — PR #82 NOT YET ACCEPTED
- Branch `feature/ui-ready-upstream-adapters-20261104` from main `fc731190e1aa80718e3f40179e6944f0ae720d6f`; PR https://github.com/rezamahrm100-ops/hamapp-store/pull/82 .
- Source adds `scripts/build_ui_contract.py`: deterministic catalogue-digest-backed read-only engine/action model; existing review gates for F-Droid official companion, Microsoft WinGet and web; embeds generated snapshot in Android/Windows/PWA build outputs. Tests reject planned binary flags, invalid repo, unreviewed WinGet map and missing trust inputs.
- Workflow candidates: hosted CI #41891737942, Android #41891738123, Windows #41891738016, owner installable previews #41891737837, CodeQL #41891738509, PWA browser #41891737842, supply chain #41891737814. THESE ARE INITIAL STARTED RUNS, NOT PASS CLAIMS; later source edits create new SHA/runs.
- Read `docs/UI-BACKEND-CONTRACT.md` before native/UI revisions. UniGetUI is evaluated as MIT upstream reference but is NOT imported; adding its full GUI would duplicate current WinGet capability and complicate the requested dedicated UI. No new production key, publisher or package approval. PR #72 official F-Droid in-client v2 install/update still requires exact acceptance. Overall product still PARTIAL.

## RUN16 accepted engine integration and transition to UI campaign (2026-11-04)

- Actual live source at acceptance: PR #72 merge main `791b1c562ba310e4f592fdfa7f9103bf416d066b`, PR #82 merge main `f3dbd0f2d1c5e3fae5ccee877d035e3594342ee4`. The older PR #82 candidate note above is historical and SUPERSEDED by this acceptance section.
- PR #72 real official F-Droid in-client v1 install + signed-test-repo v2 update on Android emulator: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41694151059 SUCCESS, validated true client APK GET and independently checked native installed version 1 and 2 bytes and signer. Also CI #41694151047, CodeQL #41694151471, supply chain #41694151109 SUCCESS. Disposable test signer/HTTPS only.
- PR #82 exact tested head `c81e1156c56c737d86cd30d4620f7582ef80b92e`, all 12 workflow conclusions SUCCESS before merge:
  - Hosted Linux+Windows CI: #41893624391
  - Android preview APK build: #41893624649
  - Windows preview EXE, authentic hosted NSIS install/upgrade/downgrade/uninstall: #41893624475
  - Owner-downloadable Android APK and Windows EXE+unsigned NSIS preview artifacts: #41893624072
  - Real Chromium PWA: #41893624266
  - CodeQL: #41893624789
  - Source supply-chain scan: #41893624377
  - Actual ClamAV APK scan: #41893624580
  - Official F-Droid launch+repo Intent: #41893624157
  - Actual official F-Droid in-client signed-test-repo install+update: #41893625232
  - Android native emulator UI smoke: #41893624831
  - Android debug two-version upgrade: #41893624806
- Implemented `scripts/build_ui_contract.py` deterministic `hamapp-ui-backend-v1`, negative trust-boundary unit tests, generated shared capability files in Android assets, Windows owner-preview EXE and website, native Android `FdroidEngine.java` official-client action abstraction, hosted jobs verifying all generations.
- Third-party reuse: F-Droid official installed companion and fdroidserver, Microsoft WinGet. UniGetUI was evaluated but deliberately NOT bundled, because it wraps existing WinGet and would introduce a redundant GUI, dependencies and maintenance work before the explicitly requested custom UI design. No private sources, production keys or dangerous permissions added.
- Engineering acceptance: **PASS for THIS UI-backend/upstream reuse tranche; global HamApp production store still PARTIAL**. Public Android repository registry null, Windows approved Winget map empty, all three public catalogue entries planned, true developer signers/MFA/issuer/trust roots and HTTPS production publisher service not authorized, owner real phone/Windows device acceptance absent. DEBUG APK and unsigned Windows setup are owner test only.
- Next integrated UI campaign: native Android/Windows and PWA premium Persian RTL design with real app detail/navigation/keyboard/accessibility, connected to `hamapp-ui-backend-v1` and existing trust/installer adapters. Do not reopen working package-manager infrastructure without an evidenced defect.

## RUN17 — real-use preview accepted via existing open-source package managers (2026-11-04)

- Source: PR #84 https://github.com/rezamahrm100-ops/hamapp-store/pull/84; tested exact head `bc2019f44ad733b07bbcfc7e490c680c329142b1`, merge main `7095d11c4ca1210014ad279f05ef1b4eb737f13d`.
- Implemented: Android native opt-in public F-Droid companion launcher with official HTTPS fallback; scoped package visibility, no INTERNET/REQUEST_INSTALL_PACKAGES. Existing private F-Droid app install remains approval-gated. Android native app details.
- Implemented: Windows native WinGet Explorer with strict source/ID/query parsing, official WinGet `search` + `show`, exact interactive user-confirmed third-party install/upgrade, no bypass/elevation/EULA autoaccept, independent official export installed-version readback, and user selection identity race protection. Separate from HamApp publisher-approved catalogue, which remains empty.
- Web public external source cards and accessible visible labels; SW cache upgraded. No phantom approved releases.
- All **12** exact-HEAD workflows SUCCESS:
  1. Hosted Linux/Windows CI: #41898734129
  2. CodeQL: #41898734311
  3. Real Chromium/PWA accessibility+offline: #41898734175
  4. Hosted source supply-chain scan: #41898734025
  5. ClamAV APK signature scan: #41898734527
  6. Android native APK build: #41898734029
  7. Owner installable Android debug APK + Windows unsigned EXE/NSIS: #41898734093
  8. Windows native EXE + actual isolated NSIS lifecycle and disposable certificate tests: #41898735266
  9. Android emulator UI smoke (public launcher enabled / private install disabled): #41898734085
  10. Android two-version debug upgrade/downgrade: #41898734253
  11. Official signed F-Droid companion intent: #41898734221
  12. Official F-Droid native signed-repo v1→v2 in-client APK install/update: #41898734010
- Downloadable short-lived owner artifacts on #41898734093: `HamApp-Android-Owner-Test-APK` artifact #13356768640 and `HamApp-Windows-Owner-Test-EXE-Setup` artifact #13355929375. ZIP includes SHA256SUMS + Persian README. These were built from feature branch; new main-only builds may have separately generated hashes.
- IMPORTANT distinction: **PASS for installable, functional personal-use upstream-source preview engineering**; no actual owner physical-device install/use has been independently accepted and whole HamApp production marketplace remains **PARTIAL**. Windows third-party packages come from the official WinGet source and are user-selected with OS prompts; HamApp has NOT independently audited those external signers nor committed a production installer certificate. F-Droid public browser delegates installation to official GPL client. Production application listings still planned-only, no publishing credentials, stable signed F-Droid public origin/key, Windows Authenticode, owner real device QA, branch ruleset or complete multi-publisher commercial marketplace.
- Next: owner installs/tests the two downloadable previews; fix any real device UX failures, then finish bespoke Persian RTL UI across 3 clients without overwriting proven upstream management logic. See `docs/USABLE-PREVIEW-UPSTREAM-2026-11-04.md`.

## RUN18 accepted professional UI foundation (2026-11-04)

- PR #86 https://github.com/rezamahrm100-ops/hamapp-store/pull/86 merged main `af33be11479a8728a27387a67b0030a58613b4e3` after exact head `754dec30f0bfc1445cb9c919cdc02d97db2849c9` passed **12/12** GitHub workflows.
- Technology actually incorporated: Google Android Material Components 1.14.0 and Material 3 theme/buttons/search/rounded catalog cards for Java native Android; ttkbootstrap 2.2.6 with modern themed native ttk controls for Windows (pinned in GitHub EXE/NSIS builds, stock ttk fallback for source); no CDN/vendored frontend frameworks, bespoke premium RTL offline-compatible PWA CSS with Tabler MIT design influence. Licensing/decisions in `docs/ATLAS-UI-OPEN-SOURCE-INTEGRATION.md`.
- Real acceptance evidence: CI #41910093358; CodeQL #41910093313; Chromium PWA WCAG and offline #41910093373; native Android debug APK/lint/aapt allowlist #41910093372; native Windows EXE, real isolated NSIS install/upgrade/downgrade/uninstall and disposable cryptographic checks #41910093274; owner Android+Windows binary artifact packaging #41910093475; Android emulator native UI #41910093452; Android debug v1→v2 #41910093314; verified official F-Droid intent #41910093310; actual in-client F-Droid signed test repo/install v1→v2 #41910093744; ClamAV #41910093465; source scan #41910093638: ALL CONCLUSIONS SUCCESS.
- Android official aapt surfaced exact AndroidX app-scoped signature receiver guard `ir.hamapp.store.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`; exact allowlist updated with independent negative malformed/wrong-package tests. No internet, direct package-install, arbitrary broadcaster or additional powerful permission granted.
- Owner artifacts: https://github.com/rezamahrm100-ops/hamapp-store/actions/runs/41910093475 — Android debug APK artifact #13361458489 and Windows portable+unsigned NSIS artifact #13361933549. The previous older preview links have been superseded. Preview files include manifest/hash instructions. End-user physical device acceptance **NOT PROVEN** and Android debug and Windows unsigned lack production publisher identity.
- Verdict: **PASS for this UI integration/owner installable preview**, whole HamApp marketplace and publisher production readiness remain **PARTIAL**. Testable F-Droid and WinGet external browsing remain separately scoped; branded approved download store still has no real publisher release identity. Next: test preview on owner's Android/Windows devices and gather precise usability feedback; do not begin another redundant engine replacement.

## RUN19 — owner-ready WinGet lifecycle and verified preview binaries (2026-11-05)

- PR #88 https://github.com/rezamahrm100-ops/hamapp-store/pull/88 merged main `6acf4297393d5685da2bd0def474befcf9300fc1` after exact-head `2ba38498477385449567fffb8cbfcab4c9f6b6af` hosted **5/5 SUCCESS**.
- Hosted checks: Linux/Windows source CI #41914613684; CodeQL #41914614831; source scan #41914614082; Android native APK + Windows portable EXE/unsigned per-user NSIS, hashes, Persian notes and one-click SHA256 verifier #41914613853; real isolated Windows NSIS install v1→v2/rollback denial/uninstall, ephemeral signing trust negative checks #41914615049. All SUCCESS. Real hosted CMD/PowerShell accepted correct manifest SHA256 and rejected tampered EXE; workflow exit status accepted after negative test.
- WinGet community package discovery previously worked. This run added private local **installed package inventory**, exact-source/ID read-only preflight, user-confirmed interactive uninstall with independent missing-installed-ID postcondition, and upgrade readback requiring newer version, plus tests for wrong/duplicate IDs/source and no private inventory upload. These are **function implementations**, not independent install/uninstall on the owner's PC.
- Owner test artifacts produced at run #41914613853: Android `HamApp-Android-Owner-Test-APK` artifact #13363542959 (debug signed), Windows `HamApp-Windows-Owner-Test-EXE-Setup` artifact #13364660881 (unsigned), both 7-day; owners can run `HamApp-Verify-Preview.cmd` on extracted ZIP (SHA only, not developer signature).
- Main-only self-hosted owner QA `.github/workflows/windows-qa.yml` now triggers on Windows client changes, with verified workflow security boundary for trusted main only, read-only winget version and Python tests, no PR trigger. Its **actual new main-run job allocation/result remains UNVERIFIED** because connector does not provide listing of main-only runs. Do not assert runner success or prove owner device functionality from hosted tests.
- Engineering verdict: PASS for accepted additive personal-preview capabilities/hosted package QA. Entire publisher marketplace and physical owner acceptance remain PARTIAL, requiring real owner device installs, certified publisher signers, durable F-Droid key+offline backup+origin, Windows production signer, approved binary history and any commercial backend decisions. See `docs/OWNER-READY-GAP-LEDGER-2026-11-05.md`.
