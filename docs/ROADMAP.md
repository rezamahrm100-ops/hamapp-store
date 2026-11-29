# Milestones and acceptance gates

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


## V0 — first repository (implemented in this bundle)
- Public storefront + Persian RTL responsive UI.
- Client-side filters and search; initial app entries explicitly **planned**.
- Manifest, service worker, static build and tests.
- GitHub Actions CI, Pages workflow, Dependabot, opt-in Windows QA.
- One-file Windows bootstrap; first GitHub OAuth approval might be required.
- Gate: new GitHub repository exists, CI green, Pages deployed and accessible, site loads without JS errors.

## V1 — verified package distribution (NOT yet implemented)
- Inventory real current repos, license and release pipelines.
- Build metadata linking repo SHA, signed artifact, SHA256, platform and version.
- `fdroidserver` in offline/private signing environment; signed repo key fingerprint and independent backup.
- Security scanner integration, SBOM, signed release provenance, staged rollout/rollback.
- Genuine APK and Windows installer install/update QA on test devices.
- Gate: update continuity across 2 releases, corrupted artifact rejected, downgrade blocked, independent QA.

## V2 — branded native clients and management (NOT yet implemented)
- Reuse compatible F-Droid client source under GPL compliance and release a branded Android store.
- Native Windows software manager using verified installers / package sources.
- Publisher/admin dashboard, app screenshots, release notes, categories, multilingual support, download stats with consent, release review.
- Gate: verified security boundaries, installer prompt behavior, upgrade workflows and disaster recovery.

## V3 — non-commercial multi-publisher distribution (NOT yet implemented)
- Developer roles, signed publishing identities, moderation and malware review, private team distribution.
- Gate: tenant isolation and external security review.

## Scope / cost

Bootstrap creates one public storefront repository to use GitHub Free public Pages and public Actions. Proprietary app source stays in existing private repos. Hosted GitHub Actions limits, traffic conditions and external storage prices must be monitored. A registered Windows runner for this new repository is separate from runners used by other private repositories.

## V1 implementation checkpoint (2026-11-02)

- Implemented: fail-closed signer allowlist, candidate hash and signature gate, Android package/version identity check, Windows Authenticode validation, offline upstream F-Droid staging, negative tests on hosted Windows/Linux.
- Not yet accepted: real publisher identities, verified source-to-binary provenance, production F-Droid key + index + offline backup, signed installer files, malware review, independent install/update testing and public deployment.

## Current implementation correction, 2026-11-03
The historical milestone descriptions above are design goals and early-stage snapshots, not the current implementation inventory. Native Windows **unsigned preview** and native Android **debug preview** now exist; real browser/mobile accessibility, source scanning and hosted Android debug QA have been accepted. Recent integrated PRs #51–#53 complete a **local-only** token-authenticated publisher transport, real two-version disposable F-Droid signed index and independent-volume temporary key restore/re-sign tests. See [ENGINEERING-CLOSURE-2026-11-03-RUN5.md](ENGINEERING-CLOSURE-2026-11-03-RUN5.md). This does NOT complete V1 production signed app distribution, V2 full native store workflows or V3 authenticated multi-publisher marketplace. Real production signer/origin/physical-device/account gates remain.
