#!/usr/bin/env bash
# Isolated *real upstream* F-Droid client + signed throwaway repository trial.
# Not an owner/publisher cert, not production and never a real owner device.
set -euo pipefail
test "${GITHUB_ACTIONS:-}" = true
test "${RUNNER_OS:-}" = Linux
base="$RUNNER_TEMP/hamapp-fdroid-real-official-client-lab"
state="$base/state.json"
request_log="$base/requests.jsonl"
out=dist/fdroid-real-client-probe
mkdir -p "$out"
test -s "$state"
test -s "$RUNNER_TEMP/hamapp-official-fdroid/F-Droid.apk"
fp=$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["fingerprint"])' "$state")
[[ "$fp" =~ ^[A-Fa-f0-9]{64}$ ]]
# Real host HTTP is visible ONLY to this disposable Android emulator on
# 10.0.2.2. The filesystem webroot contains signed files, never config.yml.
python3 scripts/fdroid_client_private_repo_server.py > "$base/http-server-private.log" 2>&1 &
server_pid=$!
trap 'kill "$server_pid" 2>/dev/null || true; wait "$server_pid" 2>/dev/null || true; rm -rf "$base" "$RUNNER_TEMP/hamapp-official-fdroid" dist/android-two-version' EXIT

ready=false
for t in $(seq 1 24); do
  if curl --cacert "$base/tls/ca.pem" -fsS --max-time 3 "https://localhost:8975/fdroid/repo/index-v2.json" -o "$base/host-index-check.json"; then
    ready=true
    break
  fi
  sleep 1
done
test "$ready" = true
# Keep this host curl DISTINCT from F-Droid client requests in the observed log.
: > "$request_log"
adb wait-for-device
# ONLY in a disposable rooted hosted Android emulator: install a temporary
# public test CA certificate into Android system trust. This is needed because
# the official current F-Droid APK handles fdroidrepos HTTPS, not legacy
# fdroidrepo HTTP. No real owner Android device, production CA or secrets.
test -s "$base/tls/ca.pem"
adb root > "$base/emulator-root-only.txt" 2>&1
adb wait-for-device
# Android 33 Google APIs boots dm-verity enforced; an adb remount may
# return success while /system is still read-only until a reboot.
# Change verity ONLY on this freshly created disposable hosted emulator.
if ! adb disable-verity > "$base/emulator-disable-verity.txt" 2>&1; then
  echo "EPHEMERAL_EMULATOR_CANNOT_DISABLE_VERITY_FOR_TEST_CA" >&2
  exit 1
fi
adb reboot
adb wait-for-device
for boot_attempt in $(seq 1 45); do
  if adb shell getprop sys.boot_completed | grep -q '^1'; then
    break
  fi
  sleep 2
done
adb shell getprop sys.boot_completed | grep -q '^1'
adb root > "$base/emulator-root-after-reboot.txt" 2>&1
adb wait-for-device
if ! adb remount > "$base/emulator-remount-only.txt" 2>&1; then
  echo "ISOLATED_EMULATOR_SYSTEM_CA_INSTALL_NOT_AVAILABLE" >&2
  exit 1
fi
subject_hash=$(openssl x509 -subject_hash_old -noout -in "$base/tls/ca.pem")
[[ "$subject_hash" =~ ^[0-9a-fA-F]{8}$ ]]
adb push "$base/tls/ca.pem" "/sdcard/Download/hamapp-disposable-ci-ca.pem" >/dev/null
adb shell "cp /sdcard/Download/hamapp-disposable-ci-ca.pem /system/etc/security/cacerts/$subject_hash.0"
adb shell "chmod 0644 /system/etc/security/cacerts/$subject_hash.0"
adb shell "test -s /system/etc/security/cacerts/$subject_hash.0"
echo "DISPOSABLE_TEST_CA_INSTALLED_ON_ROOTED_EMULATOR_ONLY"
# Exercise HamApp's actual embedded verifier, HttpManager and Room import
# against the same signed v1 lab. Reverse port 443 on the disposable device
# so the production no-custom-port HTTPS policy remains unchanged.
adb reverse tcp:443 tcp:8975
python3 scripts/build_android_catalog.py
gradle --no-daemon -p android :app:assembleDebug :app:assembleDebugAndroidTest
adb install -r android/app/build/outputs/apk/debug/app-debug.apk | grep -F Success
adb install -r android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk | grep -F Success
: > "$request_log"
adb shell am instrument -w -r \
  -e class ir.hamapp.store.EmbeddedSignedNetworkTest \
  -e hamappSignedLabFingerprint "$fp" \
  ir.hamapp.store.test/androidx.test.runner.AndroidJUnitRunner \
  | tee "$out/embedded-network-instrumentation.txt"
grep -Fq 'OK (1 test)' "$out/embedded-network-instrumentation.txt"
python3 - "$request_log" <<'PY'
import json,sys
events=[json.loads(line) for line in open(sys.argv[1],encoding="utf-8") if line.strip()]
assert any(e["method"]=="GET" and e["path"]=="/fdroid/repo/entry.jar" for e in events), "no signed entry request"
assert any(e["method"]=="GET" and e["path"]=="/fdroid/repo/index-v2.json" and "HamApp/0.1" in e["agent"] for e in events), "no actual upstream HttpManager GET"
PY
echo "EMBEDDED_SIGNED_NETWORK_ROOM_AND_HTTP_MANAGER_VERIFIED"
adb uninstall ir.hamapp.store.test | grep -F Success
adb uninstall ir.hamapp.store | grep -F Success
adb reverse --remove tcp:443
: > "$request_log"
adb install -r "$RUNNER_TEMP/hamapp-official-fdroid/F-Droid.apk" | grep -F Success
adb shell pm path org.fdroid.fdroid | grep -F package:
# Some official client versions have no usable exported LAUNCHER activity on
# Android 33 first boot. A launcher monkey failure is not repository evidence
# and should not prevent testing the actual exported ACTION_VIEW handler.
if adb shell monkey -p org.fdroid.fdroid -c android.intent.category.LAUNCHER 1 > "$base/launcher-private.txt" 2>&1; then
  echo "OPTIONAL_OFFICIAL_FDROID_LAUNCHER_WORKED"
else
  echo "OPTIONAL_OFFICIAL_FDROID_LAUNCHER_UNAVAILABLE; TEST_REAL_REPO_INTENT_DIRECTLY"
fi
sleep 3
# Confirmed against the current official F-Droid AndroidManifest:
# only fdroidrepos:// is exported, which maps to HTTPS. The older unhandled
# fdroidrepo:// scheme previously failed Android activity resolution.
# This temporary CA and HTTPS URL exist ONLY within the hosted emulator.
uri="fdroidrepos://10.0.2.2:8975/fdroid/repo/?fingerprint=$fp"
if ! adb shell am start -W -a android.intent.action.VIEW \
  -c android.intent.category.BROWSABLE -p org.fdroid.fdroid -d "$uri" > "$base/intent-private.txt" 2>&1; then
  echo "OFFICIAL_FDROID_REPO_HTTP_INTENT_REJECTED_BY_ANDROID" >&2
  sed -E 's/fingerprint=[[:xdigit:]]{64}/fingerprint=[EPHEMERAL-PUBLIC-PIN]/g' "$base/intent-private.txt" | tail -n 14 >&2
  exit 1
fi
if ! grep -Fq 'Status: ok' "$base/intent-private.txt"; then
  echo "OFFICIAL_FDROID_REPO_HTTP_INTENT_NON_OK_STATUS" >&2
  sed -E 's/fingerprint=[[:xdigit:]]{64}/fingerprint=[EPHEMERAL-PUBLIC-PIN]/g' "$base/intent-private.txt" | tail -n 14 >&2
  exit 1
fi
echo "OFFICIAL_FDROID_REAL_SIGNED_REPO_ADD_INTENT_SENT"
request_count() {
  python3 - "$request_log" <<'PY'
import json,sys
try:
    lines=open(sys.argv[1],encoding="utf-8").read().splitlines()
    events=[json.loads(line) for line in lines if line]
    print(sum(1 for event in events
      if event.get("method")=="GET"
      and event.get("path") in ("/fdroid/repo/index-v2.json","/fdroid/repo/entry.jar","/fdroid/repo/index.jar")
      and "curl" not in event.get("agent","").lower()
      and "python" not in event.get("agent","").lower()))
except (ValueError,OSError):
    print(0)
PY
}
click_actual_accessible_control() {
  if adb shell uiautomator dump /sdcard/hamapp-fdroid-live.xml > "$base/uiauto-private.txt" 2>&1 \
    && adb pull /sdcard/hamapp-fdroid-live.xml "$base/window.xml" >/dev/null 2>&1; then
    local point x y
    # Previously captured REAL F-Droid screenshots show an Android 13
    # notification permission prompt covering the "Add repository" screen.
    # On this disposable emulator, DENY that unrelated permission using its
    # actual accessible "Don't allow" label; never silently grant it.
    point=$(python3 scripts/fdroid_client_accessible_ui.py \
      --xml "$base/window.xml" --deny-notification-prompt) || point=""
    if [ -n "$point" ]; then
      read -r x y <<< "$point"
      if [[ "$x" =~ ^[0-9]+$ && "$y" =~ ^[0-9]+$ ]]; then
        adb shell input tap "$x" "$y"
        echo "OFFICIAL_FDROID_UNNECESSARY_NOTIFICATION_PERMISSION_DENIED_ON_DISPOSABLE_EMULATOR"
        return 0
      fi
    fi
    # A real official F-Droid Filter tutorial blocks v2 refresh on Android 33.
    # This was captured in failed post-merge main run #41648433814. Dismiss
    # ONLY its actual small F-Droid-owned visible "Got it" control.
    point=$(python3 scripts/fdroid_client_accessible_ui.py \
      --xml "$base/window.xml" --dismiss-onboarding) || point=""
    if [ -n "$point" ]; then
      read -r x y <<< "$point"
      if [[ "$x" =~ ^[0-9]+$ && "$y" =~ ^[0-9]+$ ]]; then
        adb shell input tap "$x" "$y"
        echo "OFFICIAL_FDROID_REAL_ONBOARDING_TIP_DISMISSED"
        return 0
      fi
    fi
    point=$(python3 scripts/fdroid_client_accessible_ui.py --xml "$base/window.xml") || return 0
    read -r x y <<< "$point"
    if [[ "$x" =~ ^[0-9]+$ && "$y" =~ ^[0-9]+$ ]]; then
      adb shell input tap "$x" "$y"
    fi
  fi
}
found=false
for n in $(seq 1 24); do
  click_actual_accessible_control
  sleep 3
  if [ "$(request_count)" -ge 1 ]; then
    found=true
    break
  fi
done
adb exec-out screencap -p > "$out/official-client-after-repo-intent.png" || true
if [ "$found" != true ]; then
  echo "OFFICIAL_FDROID_CLIENT_DID_NOT_FETCH_SIGNED_REPO_FROM_EMULATOR" >&2
  exit 1
fi
v1_sha=$(sha256sum "$base/webroot/fdroid/repo/index-v2.json" | awk '{print $1}')
echo "OFFICIAL_FDROID_REAL_TEST_SIGNED_INDEX_V1_REQUEST_OBSERVED"
# A real network GET is only a preview. The observed official screen
# still showed an "Add repository" consent button. Require explicitly tapping
# that TRUE F-Droid UI button before treating the repository as enrolled.
clicked=false
# Only the exact live clickable Add repository control may initiate consent.
# Give the genuine client time to finish the signed index preview after GET,
# instead of confusing its in-progress spinner with a second required tap.
for add_attempt in $(seq 1 24); do
  if adb shell uiautomator dump /sdcard/hamapp-fdroid-live.xml > "$base/add-uiauto-private.txt" 2>&1 \
     && adb pull /sdcard/hamapp-fdroid-live.xml "$base/add-window.xml" >/dev/null 2>&1; then
    add_point=$(python3 scripts/fdroid_client_accessible_ui.py \
      --xml "$base/add-window.xml" --confirm-repository-add) || add_point=""
    if [ -n "$add_point" ]; then
      read -r add_x add_y <<< "$add_point"
      if [[ "$add_x" =~ ^[0-9]+$ && "$add_y" =~ ^[0-9]+$ ]]; then
        adb shell input tap "$add_x" "$add_y"
        clicked=true
        break
      fi
    fi
  fi
  sleep 2
done
if [ "$clicked" != true ]; then
  echo "OFFICIAL_FDROID_ADD_REPOSITORY_BUTTON_NOT_VERIFIABLY_TAPPED" >&2
  exit 1
fi
echo "OFFICIAL_FDROID_NATIVE_ADD_REPOSITORY_BUTTON_ACTUALLY_TAPPED"
# Let F-Droid's real repository addition/SQLite transaction complete before
# independently signing/serving the v2 index. Do not infer commit from a GET.
sleep 14
# Genuine upstream F-Droid UI only: no direct ADB APK install or PM injection.
python3 scripts/fdroid_official_inclient_install_emulator.py --stage 1

# Re-sign actual index with same throwaway repository key after placing
# actual higher-version APK, and force the UI refresh on the emulator.
python3 scripts/fdroid_client_private_repo_lab.py --version 2 \
  --apk dist/android-two-version/v2.apk --source-sha "$GITHUB_SHA"
v2_sha=$(sha256sum "$base/webroot/fdroid/repo/index-v2.json" | awk '{print $1}')
test "$v1_sha" != "$v2_sha"
# A fdroidrepos:// deep link reopens the *Add repository preview*, which
# can HTTP GET v2 WITHOUT updating the already-saved repository metadata.
# Require the real official installed repo Details -> "Check for updates"
# app-owned button. Upstream RepoDetails invokes RepoUpdateWorker.updateNow().
: > "$request_log"
python3 scripts/fdroid_official_repo_refresh_ui.py
v2_seen=false
for n in $(seq 1 30); do
  sleep 2
  if [ "$(request_count)" -ge 1 ]; then
    v2_seen=true
    break
  fi
done
adb exec-out screencap -p > "$out/official-client-after-index-v2.png" || true
if [ "$v2_seen" != true ]; then
  echo "OFFICIAL_FDROID_SAVED_REPO_FORCED_REFRESH_DID_NOT_FETCH_SIGNED_INDEX_V2" >&2
  exit 1
fi
# The index GET is only request evidence; give the real F-Droid Room DB
# update, post-processing and app-update calculation time to finish.
sleep 18
echo "REAL_OFFICIAL_FDROID_SAVED_REPO_FORCE_REFRESH_V2_HTTP_REQUEST_OBSERVED"
# Actual app update through the official F-Droid UI only, with native Android
# package-manager version, installed bytes, signer and APK GET checks.
python3 scripts/fdroid_official_inclient_install_emulator.py --stage 2
# Unlike observing index GET requests, the client itself must have durably
# recorded the test repository under its REAL private Room/SQLite DB.
# Pull a bounded snapshot from the disposable rooted emulator only; discard
# its bytes before artifact upload and retain a non-secret proof receipt.
python3 scripts/fdroid_official_repo_db_probe.py \
  --source-sha "$GITHUB_SHA" --fingerprint "$fp" \
  --receipt "$out/private-repository-db-proof.json"
test -s "$out/private-repository-db-proof.json"
FDROID_LAB="$base" FDROID_INDEX_V1="$v1_sha" FDROID_INDEX_V2="$v2_sha" python3 - <<'PY'
import hashlib,json,os
from pathlib import Path
base=Path(os.environ["FDROID_LAB"])
state=json.loads((base/"state.json").read_text("utf-8"))
assert len(state["versions"])==2
db_proof=json.loads(Path("dist/fdroid-real-client-probe/private-repository-db-proof.json").read_text("utf-8"))
assert db_proof["source_sha"]==state["source_sha"]
assert db_proof["independently_verified_ephemeral_repository_fingerprint"].lower()==state["fingerprint"].lower()
assert db_proof["real_official_client_repo_host_saved_in_native_sqlite"] is True
assert db_proof["actual_client_database_read_only_integrity_check_passed"] is True
assert db_proof["signature_fingerprint_persisted_in_client_database_verified"] is True
first=json.loads(Path("dist/fdroid-real-client-probe/official-inclient-installed-v1.json").read_text("utf-8"))
second=json.loads(Path("dist/fdroid-real-client-probe/official-inclient-installed-v2.json").read_text("utf-8"))
assert first["source_sha"]==second["source_sha"]==state["source_sha"]
assert first["actual_installed_version_code"]==1 and second["actual_installed_version_code"]==2
assert first["real_official_client_app_installed"] is True
assert second["real_official_client_app_updated"] is True
assert first["actual_installed_apk_sha256"]==state["versions"][0]["sha256"]
assert second["actual_installed_apk_sha256"]==state["versions"][1]["sha256"]
receipt={
"schema_version":1,
"scope":"actual-official-fdroid-client-signed-throwaway-repo-emulator-index-requests",
"source_sha":state["source_sha"],
"real_official_fdroid_client_apk_installed":True,
"disposable_signed_repo_fingerprint_verified":True,
"real_two_signed_indexes_same_disposable_key":True,
"real_version_codes":[p["version_code"] for p in state["versions"]],
"real_v1_index_sha256":os.environ["FDROID_INDEX_V1"],
"real_v2_index_sha256":os.environ["FDROID_INDEX_V2"],
"real_client_v1_signed_index_http_request_observed":True,
"real_client_v2_signed_index_http_request_observed":True,
"official_client_repository_persisted_in_database_verified":True,
"official_client_repo_signer_pin_in_database_verified":True,
"actual_fdroid_client_app_install_verified":True,
"actual_fdroid_client_app_upgrade_verified":True,
"owner_key_or_device_verified":False,
"public_release_authorized":False,
"production_ready":False
}
Path("dist/fdroid-real-client-probe/receipt.json").write_text(
 json.dumps(receipt,sort_keys=True,indent=2)+"\n",encoding="utf-8")
PY
echo "ACTUAL_FDROID_CLIENT_SIGNED_REPO_NATIVE_DB_CERT_PIN_AND_INCLIENT_V1_TO_V2_APK_INSTALL_UPDATE_VERIFIED"
