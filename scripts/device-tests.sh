#!/usr/bin/env bash
set -euo pipefail
project_dir=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
if [[ $# -gt 1 ]]; then echo "Choose one test mode." >&2; exit 2; fi
mode=${1:---all}
case "$mode" in --all|--workflows|--visual-only|--record-visuals|--visual-negative-control|--notifications-denied) ;; *) echo "Usage: $0 [--all|--workflows|--visual-only|--record-visuals|--visual-negative-control|--notifications-denied]" >&2; exit 2 ;; esac
if [[ -n ${ANDROID_HOME:-} && -x "$ANDROID_HOME/platform-tools/adb" ]]; then adb_bin="$ANDROID_HOME/platform-tools/adb"; else adb_bin=$(command -v adb); fi
app=io.github.pietvdberg.runningcoach
runner="$app.test/$app.CoachTestRunner"
visual="$app.VisualRegressionTest"
report_dir="$project_dir/app/build/reports/device-testing"
mkdir -p "$report_dir"
# The production database is never cleared, uninstalled, copied or used as a fixture.
"$adb_bin" get-state >/dev/null
original_permission=$("$adb_bin" shell dumpsys package "$app" | sed -n 's/.*android.permission.POST_NOTIFICATIONS: granted=\([^, ]*\).*/\1/p' | head -1)
restore_runtime() {
    if [[ "$original_permission" == true ]]; then "$adb_bin" shell pm grant "$app" android.permission.POST_NOTIFICATIONS >/dev/null;
    elif [[ "$original_permission" == false ]]; then "$adb_bin" shell pm revoke "$app" android.permission.POST_NOTIFICATIONS >/dev/null; fi
    "$adb_bin" shell am force-stop "$app" >/dev/null
    "$adb_bin" shell am start -n "$app/.MainActivity" >/dev/null
}
trap restore_runtime EXIT
"$adb_bin" install -r "$project_dir/app/build/outputs/apk/debug/app-debug.apk"
"$adb_bin" install -r "$project_dir/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
args=(-w)
case "$mode" in
    --notifications-denied) "$adb_bin" shell pm revoke "$app" android.permission.POST_NOTIFICATIONS; args+=(-e class "$app.NotificationIntegrationTest" -e expectNotifications denied) ;;
    *) "$adb_bin" shell pm grant "$app" android.permission.POST_NOTIFICATIONS; args+=(-e expectNotifications granted) ;;
esac
case "$mode" in
    --workflows) args+=(-e notClass "$visual") ;;
    --visual-only|--record-visuals|--visual-negative-control) args+=(-e class "$visual") ;;
esac
if [[ "$mode" == --record-visuals ]]; then args+=(-e recordScreenshots true); fi
if [[ "$mode" == --visual-negative-control ]]; then args+=(-e visualNegativeControl true); fi
log="$report_dir/${mode#--}.log"
"$adb_bin" shell am instrument "${args[@]}" "$runner" | tee "$log"
if [[ "$mode" == --visual-negative-control ]]; then
    # Android instrumentation can exit zero even when JUnit fails.
    if ! grep -q 'failed to match reference image' "$log" || grep -q '^OK (' "$log"; then echo 'Negative control did not prove a visual mismatch.' >&2; exit 1; fi
    echo 'Negative control passed: changed UI was rejected without recording.'
else
    if ! grep -Eq '^OK \([1-9][0-9]* tests?\)' "$log" || grep -q 'FAILURES!!!\|INSTRUMENTATION_FAILED\|Process crashed' "$log"; then echo "Instrumentation failed; see $log" >&2; exit 1; fi
fi
if [[ "$mode" == --record-visuals ]]; then
    mkdir -p "$project_dir/app/src/androidTest/screenshots"
    "$adb_bin" pull "/sdcard/Android/data/$app/files/dropshots/reference/screens" "$project_dir/app/src/androidTest/screenshots/"
    echo 'Review references, rebuild the test APK, then run --visual-only. Recording is never a CI validation step.'
fi
