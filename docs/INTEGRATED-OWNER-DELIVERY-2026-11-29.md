# Integrated non-commercial owner delivery

The three artifacts from **one** accepted owner-installable-previews Actions run
must be downloaded into separate `android`, `windows`, and `service`
directories. The exact source checkout used to build those artifacts is needed.

```sh
python scripts/assemble_owner_delivery.py --root dist/owner-preview --source-sha <exact-40-character-commit> --output dist/HamApp-Owner-Test-Bundle.zip
```

This command uses existing native preview inspection and backend kit generation
contracts. It refuses mixed source revisions, mismatched checksums, unexpected
files and any service archive member that differs from the checked-out source.
The resulting ZIP contains the Android APK, Windows setup and portable EXE,
service ZIP, their instructions, checksums and a combined receipt.

The combined ZIP is a **test-only** artifact, not proof of production signing,
publisher trust, physical installation, deployment or authorization to publish.
Keep the actual workflow ID and provenance separately. No automatic public
publication is enabled. No marketplace payments or commercial features.

Remaining engineering: full F-Droid persistent database/delta/mirror/download
lifecycle and owner-reviewed promotion/revocation, plus real signed repository
and account setup. All scope and security gates in AGENTS.md still apply.
