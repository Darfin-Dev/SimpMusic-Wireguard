# SimpMusic 2.8.0 WireGuard — Custom Release Official-Build Check Fix

This source archive retains the existing WireGuard app-traffic implementation and adds one narrowly scoped change for locally built Release APKs.

## Why the warning appeared

The Android app checks both the package name and the signing certificate against the official F-Droid signing-key metadata. This source uses `com.maxrave.simpmusic`, but an APK signed with a locally generated `simpmusic-release.jks` has a different certificate from the official F-Droid release. The app therefore displays its `Unofficial app` blocking screen.

## What this change does

- Keeps the existing application ID unchanged: `com.maxrave.simpmusic`.
- Adds `BuildConfig.ALLOW_CUSTOM_RELEASE=true` to the Release build type.
- Skips only the in-app official-certificate gate for this self-built Release variant.
- Leaves WireGuard, networking, playback, and other app features unchanged.

This is **not** Morphe's APK-level `Spoof signature` patch. That patch reports the signing certificate extracted from the APK used as its input. Applying it to an APK already signed with a private custom key would report that custom key, not magically recover the official F-Droid key. The source-level custom-release allowance is the appropriate route for this source-built APK.

## Core submodule

The source ZIP does not contain the `core` Git submodule. Keep the already restored v2.8.0-matching `core` directory in `SimpMusic-2.8.0`; do not delete it when extracting this archive. Before building, confirm:

```bash
test -d core/service/loginSync && echo "CORE OK" || echo "CORE MISSING"
```

## Build

```bash
./gradlew clean
./gradlew :androidApp:assembleRelease --no-daemon
```

The Universal APK is normally generated at:

`androidApp/build/outputs/apk/release/androidApp-universal-release-unsigned.apk`

Check the actual output with `find` before signing.
