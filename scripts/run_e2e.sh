#!/usr/bin/env bash
set -euo pipefail

# End-to-end smoke run against a connected emulator/device.
# Usage: scripts/run_e2e.sh [package]

PKG="${1:-com.sony.walkman.xperia.wm3.dev}"
ACTIVITY="$PKG/com.sony.walkman.xperia.wm3.MainActivity"
OUT="${OUT_DIR:-docs/verification/screenshots}"
mkdir -p "$OUT"

adb shell pm grant "$PKG" android.permission.READ_MEDIA_AUDIO 2>/dev/null || true
adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS 2>/dev/null || true
adb shell appops set "$PKG" MANAGE_EXTERNAL_STORAGE allow 2>/dev/null || true

adb shell am force-stop "$PKG"
adb shell am start -W -n "$ACTIVITY" >/dev/null
sleep 3
adb exec-out screencap -p > "$OUT/01-library-top.png"

# Open all songs (first icon position in default grid)
adb shell input tap 300 500
sleep 2
adb exec-out screencap -p > "$OUT/02-all-songs.png"

# Play the third track and open the player screen via mini player
adb shell input tap 500 800
sleep 2
adb shell input tap 540 2288
sleep 2
adb exec-out screencap -p > "$OUT/03-player.png"

# Media key check
adb shell input keyevent KEYCODE_MEDIA_PAUSE
sleep 1
adb shell input keyevent KEYCODE_MEDIA_PLAY
sleep 1

# Back to library, open settings
adb shell input keyevent KEYCODE_BACK
sleep 1
adb shell input keyevent KEYCODE_BACK
sleep 1
adb shell input tap 1000 210
sleep 1
adb shell input tap 620 357
sleep 2
adb exec-out screencap -p > "$OUT/04-settings.png"

echo "E2E screenshots saved to $OUT"
