#!/usr/bin/env bash
# Drives bishPLAY on an Android TV emulator with remote key presses and saves screenshots to ./shots
set -u
PKG="${PKG:-com.bish.play.debug}"
APK="$1"; STEPS="${2:-tools/bish/steps.txt}"
mkdir -p shots
adb wait-for-device
adb shell settings put global window_animation_scale 1
adb shell wm size; adb shell wm density
adb install -r -g "$APK"
adb logcat -c
n=0
adb() { timeout 40 adb "$@"; }  # a stuck emulator must not hold up the whole run
while IFS= read -r line <&3 || [ -n "$line" ]; do
  line="${line%%#*}"; set -- $line; [ $# -eq 0 ] && continue
  cmd="$1"; shift
  case "$cmd" in
    launch) adb shell monkey -p $PKG -c android.intent.category.LEANBACK_LAUNCHER 1 >/dev/null 2>&1 ;;
    key) for k in "$@"; do adb shell input keyevent "KEYCODE_$k"; sleep 0.6; done ;;
    hold) adb shell input keyevent --longpress "KEYCODE_$1" ;;
    text) adb shell input text "$*" ;;
    sleep) sleep "$1" ;;
    open) adb shell am start -a android.intent.action.VIEW -d "$1" $PKG >/dev/null ;;
    shell) adb shell "$*" ;;
    shot) n=$((n+1)); f=$(printf "shots/%02d_%s.png" "$n" "$1"); adb exec-out screencap -p > "$f"; echo "$f $(stat -c%s "$f")" ;;
  esac
done 3< "$STEPS"
adb logcat -d -v time | grep -E "E AndroidRuntime|E/AndroidRuntime|FATAL|ANR in|I/System.out|HeroBadge|TraktHttp|TraktAuth" | cut -c1-400 | tail -200 > shots/logcat.txt
exit 0
