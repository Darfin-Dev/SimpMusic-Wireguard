#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
CRATE="$ROOT/androidApp/src/main/rust/wireguard"
OUT="$ROOT/androidApp/src/main/jniLibs"
NDK_VERSION="27.2.12479018"

# Keep toolchains in the user's home directory. The first Gradle build downloads
# them once; subsequent builds reuse the installed toolchains and Cargo cache.
CARGO_HOME="${CARGO_HOME:-$HOME/.cargo}"
RUSTUP_HOME="${RUSTUP_HOME:-$HOME/.rustup}"
export CARGO_HOME RUSTUP_HOME
export PATH="$CARGO_HOME/bin:$PATH"

if ! command -v curl >/dev/null 2>&1; then
  echo "curl is required to install Rust and Android NDK automatically." >&2
  exit 1
fi

if ! command -v rustc >/dev/null 2>&1 || ! command -v cargo >/dev/null 2>&1 || ! command -v rustup >/dev/null 2>&1; then
  echo "Rust toolchain not found; installing Rust stable for this user..."
  RUSTUP_INIT="$(mktemp)"
  trap 'rm -f "$RUSTUP_INIT"' EXIT
  curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs -o "$RUSTUP_INIT"
  sh "$RUSTUP_INIT" -y --profile minimal --default-toolchain stable --no-modify-path
  rm -f "$RUSTUP_INIT"
  trap - EXIT
  export PATH="$CARGO_HOME/bin:$PATH"
fi

if ! command -v cargo-ndk >/dev/null 2>&1; then
  echo "cargo-ndk not found; installing it automatically..."
  cargo install cargo-ndk --locked
  export PATH="$CARGO_HOME/bin:$PATH"
fi

# Resolve Android SDK root from standard environment variables, local.properties,
# or common Linux Android Studio locations.
SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [[ -z "$SDK_ROOT" && -f "$ROOT/local.properties" ]]; then
  SDK_ROOT="$(sed -n 's/^sdk.dir=//p' "$ROOT/local.properties" | head -n 1)"
fi
if [[ -z "$SDK_ROOT" ]]; then
  for candidate in "$HOME/Android/Sdk" "$HOME/Android/sdk" "$HOME/android-sdk"; do
    if [[ -d "$candidate" ]]; then SDK_ROOT="$candidate"; break; fi
  done
fi
if [[ -z "$SDK_ROOT" || ! -d "$SDK_ROOT" ]]; then
  echo "Android SDK not found. Open this project once in Android Studio or set ANDROID_SDK_ROOT." >&2
  exit 1
fi

# Find the NDK version pinned in androidApp/build.gradle.kts. If it is absent,
# install it with the SDK's sdkmanager so the user still only runs Gradle.
NDK_DIR=""
for candidate in "$SDK_ROOT/ndk/$NDK_VERSION" "${ANDROID_NDK_HOME:-}" "${ANDROID_NDK_ROOT:-}"; do
  if [[ -n "$candidate" && -f "$candidate/source.properties" ]] && \
     grep -q "Pkg.Revision = $NDK_VERSION" "$candidate/source.properties"; then
    NDK_DIR="$candidate"
    break
  fi
done

if [[ -z "$NDK_DIR" ]]; then
  SDKMANAGER=""
  if command -v sdkmanager >/dev/null 2>&1; then
    SDKMANAGER="$(command -v sdkmanager)"
  elif [[ -d "$SDK_ROOT/cmdline-tools" ]]; then
    SDKMANAGER="$(find "$SDK_ROOT/cmdline-tools" -type f -name sdkmanager -perm -u+x 2>/dev/null | sort -V | tail -n 1)"
  fi
  if [[ -z "$SDKMANAGER" ]]; then
    echo "Android NDK $NDK_VERSION is missing and sdkmanager was not found under $SDK_ROOT/cmdline-tools." >&2
    echo "Install Android SDK Command-line Tools in Android Studio (SDK Manager), then rerun ./gradlew clean assembleDebug." >&2
    exit 1
  fi
  echo "Android NDK $NDK_VERSION not found; installing it with Android SDK Manager..."
  "$SDKMANAGER" --sdk_root="$SDK_ROOT" --install "ndk;$NDK_VERSION"
  NDK_DIR="$SDK_ROOT/ndk/$NDK_VERSION"
fi

if [[ ! -d "$NDK_DIR" ]]; then
  echo "Android NDK installation did not produce the expected directory: $NDK_DIR" >&2
  exit 1
fi
export ANDROID_NDK_HOME="$NDK_DIR"
export ANDROID_NDK_ROOT="$NDK_DIR"
echo "Using Android SDK: $SDK_ROOT"
echo "Using Android NDK: $ANDROID_NDK_HOME"

rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android

mkdir -p "$OUT"

# cargo-ndk resolves Cargo metadata from its working directory. Passing
# --manifest-path after the `build` subcommand is not reliably handled by
# cargo-ndk and can make it search the repository root for Cargo.toml.
# Run the command from the Rust crate directory instead.
cd "$CRATE"
cargo ndk \
  -t arm64-v8a \
  -t armeabi-v7a \
  -t x86_64 \
  -o "$OUT" \
  build --release

for abi in arm64-v8a armeabi-v7a x86_64; do
  library="$OUT/$abi/libsimpmusic_wireguard.so"
  if [[ ! -s "$library" ]]; then
    echo "Expected native library was not produced: $library" >&2
    exit 1
  fi
done

echo "WireGuard JNI libraries built successfully for arm64-v8a, armeabi-v7a, and x86_64."
