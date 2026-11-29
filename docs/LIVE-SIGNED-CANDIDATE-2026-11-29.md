# Owner-controlled live signed candidate readback

After independent approval of a public origin and repository signer and
actual private staging, verify the exact published bytes before any
catalogue promotion review:

```text
python scripts/verify_live_fdroid_candidate.py --config PATH_TO_REVIEWED_REPO_CONFIG --expected-url HTTPS_REPO_URL --expected-fingerprint INDEPENDENT_REPO_PIN --candidate PRIVATE_CANDIDATE_JSON --registry REVIEWED_SIGNERS_JSON
```

This reuses the real F-Droid JAR signature verifier, signed index hash,
exact package/versionCode/versionName/size/hash descriptor, and native
APK signature tools against the separately reviewed developer registry.
Fetches entry, index and exact APK only from the independently pinned
canonical HTTPS origin, with CA verification, no redirects, bounded bytes
and a deadline. The APK filename is selected only after the actual signed
descriptor is verified. All downloaded files are disposable. No credentials,
private keys, installation, publication or remote modification. The command
prints a readback receipt, not authorization for publication or a substitute
for owner review. Synthetic tests exercise policy only; actual public
readback requires real owner-approved DNS origin, signed index and candidate.
