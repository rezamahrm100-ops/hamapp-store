# Proposed upstream signed-object streaming transport

Use the published Apache-2.0 org.fdroid:download:0.2.0 library directly for
full index-v2 objects, after the existing cryptographic entry verification.
Reviewed upstream source mirror f-droid/fdroidclient at
d2cf05bb7805cc2a8544ae76ba6a88cc3e788721 declares version 0.2.0;
its HttpManager.get streams chunks and disables redirects. This is a source
review, not proof that the published binary exactly matches that commit.
The app independently bounds all bytes, validates the signed size and
SHA-256, applies a time limit and accepts one pinned HTTPS origin only.
It does not send credentials, installed inventory or a list of packages.

Unlike the current APK range transport, the upstream API does not expose
the complete Content-Range to this adapter. Do not silently replace the
strict resumable APK path. Keep entry.jar bootstrap on the existing
bounded strict HTTPS/JAR verifier. No unapproved alternative hosts,
mirror fallback, delta application, Tor, automatic install or background
transfer is enabled by this batch. The full-object transport accepts only
an exact signed body; upstream HTTP status handling is not the previous
strict 200-only implementation. Native tests exercise the actual upstream
URL/request API, bounded sink and tamper/short-body rejection. A live
signed-source network acceptance test is still required; synthetic tests
do not establish that the real transfer is operational.

Source: https://github.com/f-droid/fdroidclient/tree/d2cf05bb7805cc2a8544ae76ba6a88cc3e788721/libs/download
Library: https://central.sonatype.com/artifact/org.fdroid/download/0.2.0

The combined acceptance workflow now also exercises HamApp itself, before
installing the separate official client: a disposable rooted emulator trusts
only the lab CA added for the test, ADB reverse maps device loopback 443 to
the existing lab TLS server, and the production repository policy stays
unchanged. The actual app must verify entry.jar, download the exact index
via HttpManager (observed user agent), find the lab package, and commit its
Room receipt. The test removes the app and reverse mapping before the
existing official-client installation and upgrade. Pending actual CI.
