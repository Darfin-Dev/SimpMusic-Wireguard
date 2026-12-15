# WireGuard app-traffic routing fix (SimpMusic 2.8.0)

This update keeps the existing WireGuard Rust/JNI local HTTP proxy and the existing settings UI. It changes only Android app-network routing and startup restoration.

## Changes

- Install the dynamic `WireGuardProxySelector` at the beginning of `Application.onCreate()`, before Koin, Coil, or repository HTTP clients are created.
- Restore the saved WireGuard configuration during app startup. Requests fail closed while the saved setting is being restored; they are not sent directly while the tunnel is required but the local proxy is not ready.
- Replace the six common UI `HttpClient(CIO)` call sites with a platform HTTP-client factory. Android uses Ktor OkHttp (which honors the process ProxySelector); iOS keeps Darwin and desktop keeps CIO.
- Switch Android SongRecognizer's explicit Ktor client from CIO to OkHttp.
- Add the Ktor OkHttp engine dependency to Android only.

No settings UI, playback logic, search logic, metadata, or unrelated visual behavior was intentionally changed.

## Core submodule note

The `core` directory is a Git submodule and is not included in the original SimpMusic source ZIP or this generated ZIP. To avoid substituting an older `core` revision, keep the already-restored `core` directory from the previously successful SimpMusic 2.8.0 working tree when overlaying this update. The `core/service/loginSync` directory must exist before Gradle configuration.

## Validation status

Source-level checks confirmed that the six common CIO call sites and the Android SongRecognizer CIO call site were replaced. A Gradle compile could not be run in the packaging environment because the Gradle 9.8.1 distribution was not cached and outbound network access was unavailable. Device-level tunnel/IP/search/playback verification remains required.
