# Official F-Droid Room catalogue integration (proposed)

Pinned org.fdroid:database:0.2.0 and upstream IndexV2FullStreamProcessor.
No new independent SQL schema, no Kotlin UI rewrite. The existing pinned
EntryVerifier, exact size/SHA-256 check, timestamp anti-rollback and raw index
remain authoritative. Persist the certificate from the verified entry and
its version alongside the existing trusted receipt. Import only verified
bytes via upstream Room app/version DAOs in a transaction, keyed by source
address + certificate pin + exact index digest. Use upstream FTS search
on this derived metadata, then construct candidates from the verified raw
index. Cache import/search errors retain the old authenticated read path;
no unverified data authorizes an install. Legacy offline receipts without
certificate can still be browsed read-only. Source removal clears trust
first, then removes associated derived Room rows on the worker thread.

Native instrumentation uses a synthetic index and the installed disposable
debug certificate to exercise real Room insertion/query/source separation.
Actual signed-source installation tests remain required. This is not yet
full upstream RepoUpdater/delta or downloader/mirror integration; existing
strict same-origin HTTPS transport and installer checks are unchanged.

Upstream API: https://fdroid.gitlab.io/fdroidclient/libs/database/
Published library: https://central.sonatype.com/namespace/org.fdroid

The first compiled APK passed Java compilation and lint, but the merged
manifest inherited QUERY_ALL_PACKAGES from the official dependency. Explicit
manifest removal preserves the scoped visibility policy; final APK permission
allowlist remains unchanged and is required to pass on the new head.

The next attempt had a source lint false positive on the removal marker itself,
plus Maven HTTP 429 on a separate workflow. Suppress only the single lint rule
on the explicit removal element; retain lint elsewhere and the unchanged
compiled APK permission allowlist. Integrate the already-merged PR #108
resume feature and test, retaining the current main tree as the merge base.
