#!/usr/bin/env bash
set -eux
API="$1"
LOCALE="$2"
LOCALE_TAG="$3"
APK=$(find app-debug -name '*x86_64*.apk' | head -1)
if [ -z "$APK" ]; then APK=$(find app-debug -name '*.apk' | head -1); fi
test -n "$APK"
adb install -r "$APK"
if [ "$LOCALE" != "en" ]; then
  adb shell cmd locale set-app-locales --user 0 com.tarjomak.app "$LOCALE_TAG"
  # Seed the in-app language preference (same value the Settings picker writes) before first launch.
  printf '<map><string name="ui_language">%s</string></map>' "$LOCALE" | adb shell "run-as com.tarjomak.app sh -c 'mkdir -p shared_prefs; cat > shared_prefs/tarjomak_settings.xml'"
fi
adb shell am force-stop com.tarjomak.app
adb shell am start -W -n com.tarjomak.app/.MainActivity
sleep 5
adb shell dumpsys activity activities > dumpsys.txt
grep -Eq "mResumedActivity.*com.tarjomak.app|topResumedActivity.*com.tarjomak.app" dumpsys.txt
adb exec-out screencap -p > "emulator-${API}-${LOCALE}.png"
# Dismiss onboarding (Skip is top-right LTR / top-left RTL) and capture the Home screen too.
if [ "$LOCALE" = "fa" ]; then
  adb shell input tap 130 122
else
  adb shell input tap 950 122
fi
sleep 2
adb exec-out screencap -p > "emulator-${API}-${LOCALE}-home.png"
adb logcat -d > logcat.txt
if grep -E "FATAL EXCEPTION|Process: com.tarjomak.app," logcat.txt; then
  echo "Crash detected in emulator smoke flow"
  exit 1
fi
echo "Emulator smoke OK: API ${API} locale ${LOCALE}"
