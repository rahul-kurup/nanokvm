#!/usr/bin/env bash
# Launch an Android emulator windowed and install the signed release APK.
# Wayland sessions render the Qt UI through XWayland; X11 uses the host GPU.
#
# Usage: ./run.sh [AVD_NAME]
#   AVD_NAME defaults to the first configured AVD. An existing windowed emulator is reused.

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PACKAGE="org.nanokvm.mobile"
APK="$SCRIPT_DIR/app/build/release.apk"

SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/.local/share/android-sdk}}"
EMULATOR="$SDK_ROOT/emulator/emulator"
ADB="$SDK_ROOT/platform-tools/adb"

install_apk() {
  local serial="$1"
  if [[ ! -f "$APK" ]]; then
    echo "Release APK not found: $APK" >&2
    echo "Run ./build.sh to build the signed release APK, then re-run ./run.sh." >&2
    return 0
  fi

  echo "Installing $(basename "$APK") on $serial..."
  local out
  if ! out="$("$ADB" -s "$serial" install -r "$APK" 2>&1)"; then
    if grep -qiE "INSTALL_FAILED_UPDATE_INCOMPATIBLE|signatures do not match" <<<"$out"; then
      echo "Signature mismatch — uninstalling $PACKAGE and reinstalling with release.keystore."
      "$ADB" -s "$serial" uninstall "$PACKAGE" >/dev/null 2>&1 || true
      "$ADB" -s "$serial" install "$APK"
    else
      echo "$out" >&2
      echo "Install failed." >&2
      return 1
    fi
  fi

  "$ADB" -s "$serial" shell am force-stop "$PACKAGE" >/dev/null 2>&1 || true
  "$ADB" -s "$serial" shell monkey -p "$PACKAGE" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 || true
  echo "Installed and launched $PACKAGE"
}

case "${XDG_SESSION_TYPE:-}" in
  wayland) DISPLAY_SERVER=wayland ;;
  *)       DISPLAY_SERVER=x11 ;;
esac

running_serial="$("$ADB" devices | awk '$2 == "device" && $1 ~ /^emulator-/{print $1; exit}')"

if [[ -n "$running_serial" ]]; then
  windowed_running="$(ps -eo args | grep -E "[q]emu-system" | grep -- "-avd" | grep -v -- "-no-window" | head -1 || true)"
  if [[ -n "$windowed_running" ]]; then
    echo "Emulator already running: $running_serial — reusing it."
    install_apk "$running_serial"
    exit 0
  fi
  echo "Emulator $running_serial is running without a window; restarting it windowed."
  "$ADB" -s "$running_serial" emu kill >/dev/null 2>&1 || true
  for _ in $(seq 1 30); do
    [[ -z "$("$ADB" devices | awk -v s="$running_serial" '$1==s')" ]] && break
    sleep 1
  done
fi

AVD="${1:-}"
if [[ -z "$AVD" ]]; then
  AVD="$("$EMULATOR" -list-avds 2>/dev/null | sed -n '1p')"
fi
if [[ -z "$AVD" ]]; then
  echo "No AVD configured. Create one first." >&2
  exit 1
fi

case "$DISPLAY_SERVER" in
  wayland)
    export QT_QPA_PLATFORM=xcb
    GPU=swiftshader_indirect
    ;;
  *)
    GPU=host
    ;;
esac

echo "Display server: $DISPLAY_SERVER | AVD: $AVD | GPU: $GPU"
nohup "$EMULATOR" -avd "$AVD" \
  -gpu "$GPU" \
  -no-boot-anim \
  -no-snapshot-load \
  -netdelay none -netspeed full \
  > "/tmp/emulator-$AVD.log" 2>&1 &

"$ADB" wait-for-device
echo "Waiting for $AVD to finish booting..."
until [[ "$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == "1" ]]; do
  sleep 2
done

serial="$("$ADB" devices | awk '$2 == "device" && $1 ~ /^emulator-/{print $1; exit}')"
echo "Booted: $serial"
install_apk "$serial"
echo "Emulator ready: $serial — interact with the window; adb is ready."
