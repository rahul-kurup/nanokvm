#!/usr/bin/env bash
# Build the signed NanoKVM Mobile release APK.
#
# The release task emits app-release-unsigned.apk; this script signs it with
# release.keystore and copies the result to app/build/release.apk (the path run.sh
# installs). The keystore is created once so every local build uses one key.
set -euo pipefail
cd "$(dirname "$0")"

export JAVA_HOME="${JAVA_HOME:-/home/me/.local/share/jdk-21}"
export ANDROID_HOME="${ANDROID_HOME:-/home/me/.local/share/android-sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:--Djava.net.preferIPv4Stack=true}"

BUILD_TOOLS="$(find "$ANDROID_HOME/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -1)"
if [[ -z "$BUILD_TOOLS" || ! -x "$BUILD_TOOLS/apksigner" ]]; then
  echo "apksigner not found under $ANDROID_HOME/build-tools" >&2
  exit 1
fi
export PATH="$BUILD_TOOLS:$PATH"

KEYSTORE="release.keystore"
KEY_ALIAS="nanokvm"
STORE_PASS="nanokvm123"
KEY_PASS="nanokvm123"

if [ ! -f "$KEYSTORE" ]; then
  echo "Generating $KEYSTORE (alias=$KEY_ALIAS)..."
  keytool -genkeypair -keystore "$KEYSTORE" -alias "$KEY_ALIAS" \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$STORE_PASS" -keypass "$KEY_PASS" \
    -dname "CN=NanoKVM Mobile, OU=Development, O=NanoKVM, L=Bangalore, ST=Karnataka, C=IN"
fi

./gradlew :app:assembleRelease "$@"

RELEASE_TARGET="${RELEASE_TARGET:-nano}"
UNSIGNED="app/build/outputs/apk/$RELEASE_TARGET/release/app-$RELEASE_TARGET-release-unsigned.apk"
APK="app/build/release.apk"
if [[ ! -f "$UNSIGNED" ]]; then
  echo "Release APK not found: $UNSIGNED" >&2
  exit 1
fi

apksigner sign \
  --ks "$KEYSTORE" \
  --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$STORE_PASS" \
  --key-pass "pass:$KEY_PASS" \
  --out "$APK" \
  "$UNSIGNED"

apksigner verify --print-certs "$APK" >/dev/null
echo "APK: $(pwd)/$APK"
