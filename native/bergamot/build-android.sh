#!/usr/bin/env bash
# Heavy pinned build of browsermt/bergamot-translator for Android arm64.
# Run on a GitHub Actions runner; never on the weak coordinator machine.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
LOCK="$ROOT/native/bergamot/bergamot.lock.json"
PIN="$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["commit"])' "$LOCK")"
SRC="${BERGAMOT_SRC_DIR:-$ROOT/build/bergamot-src}"
OUT="${BERGAMOT_BUILD_DIR:-$ROOT/build/bergamot-android}"
ABI="${ANDROID_ABI:-arm64-v8a}"
API="${ANDROID_API_LEVEL:-26}"

if [[ ! "$PIN" =~ ^[0-9a-f]{40}$ ]]; then
  echo "Invalid pinned commit in $LOCK" >&2
  exit 1
fi

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}"
NDK="${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-$(ls -d "$SDK"/ndk/* 2>/dev/null | sort -V | tail -1 || true)}}"
if [[ -z "$NDK" || ! -d "$NDK" ]]; then
  echo "Android NDK not found; set ANDROID_NDK_HOME" >&2
  exit 1
fi

if [[ ! -d "$SRC/.git" ]]; then
  mkdir -p "$(dirname "$SRC")"
  git clone --filter=blob:none "$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["url"])' "$LOCK")" "$SRC"
fi
git -C "$SRC" fetch --depth 1 origin "$PIN"
git -C "$SRC" checkout --detach "$PIN"
git -C "$SRC" submodule update --init --depth 1

cmake -S "$SRC" -B "$OUT" \
  -DCMAKE_TOOLCHAIN_FILE="$NDK/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI="$ABI" \
  -DANDROID_PLATFORM="android-$API" \
  -DCMAKE_BUILD_TYPE=Release \
  -DBUILD_TESTING=OFF \
  -DCOMPILE_WASM=OFF \
  -DCMAKE_SHARED_LINKER_FLAGS="-Wl,-z,max-page-size=16384" \
  -DCMAKE_MODULE_LINKER_FLAGS="-Wl,-z,max-page-size=16384" \
  -DCMAKE_EXE_LINKER_FLAGS="-Wl,-z,max-page-size=16384"

cmake --build "$OUT" --parallel "${CMAKE_BUILD_JOBS:-2}"
echo "Bergamot pinned build artifacts are under $OUT"
