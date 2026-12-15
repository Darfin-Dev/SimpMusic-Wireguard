# WireGuard integration notes (SimpMusic 2.8.0)

- Integrated from the supplied Fix9 source into the supplied SimpMusic 2.8.0 source.
- WireGuard implementation is an in-app HTTP proxy using a Rust/JNI BoringTun-derived engine; it is not Android VpnService / whole-device VPN.
- WireGuard controls are placed in Settings > Network > Proxy. Enabling prompts for an app restart; disabling stops the native engine.
- Existing Proxy and WireGuard are mutually exclusive.
- WireGuard config is stored encrypted with Android Keystore AES-GCM.
- The 2.8.0 applicationId and version metadata are preserved.
- Native build requires Rust, cargo-ndk, and Android NDK 27.2.12479018; the build script attempts to install missing toolchains.
- No successful Gradle build or runtime test is claimed until separately verified.
