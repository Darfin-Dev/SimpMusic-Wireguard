# WireGuard Android native build

The WireGuard Rust/JNI engine is built automatically by the Android Gradle lifecycle.
No GitHub Actions workflow, prebuilt artifact download, or manual `.so` copy is required.

Run the normal project command:

```bash
./gradlew clean assembleDebug
```

On the first build, `native/build-wireguard-android.sh` installs Rust stable and
`cargo-ndk` into the current user's home directory when missing. It resolves the
Android SDK from `ANDROID_SDK_ROOT`, `ANDROID_HOME`, `local.properties`, or common
Linux Android Studio locations. If NDK `27.2.12479018` is not installed, it uses
Android SDK Command-line Tools (`sdkmanager`) to install it. Rust target toolchains
and Cargo dependencies are then downloaded and the JNI libraries are compiled for
`arm64-v8a`, `armeabi-v7a`, and `x86_64` into `androidApp/src/main/jniLibs/`.

The first build therefore needs network access, an Android SDK installation, and
Android SDK Command-line Tools. Later builds reuse the installed toolchains and
Cargo cache.
