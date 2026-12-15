package com.maxrave.simpmusic.wireguard

/** JNI bridge for the Mangayomi Glitch-derived BoringTun engine. */
internal object WireGuardNative {
    init {
        System.loadLibrary("simpmusic_wireguard")
    }

    /** Returns null when the config passes the Rust engine's parser, otherwise an error message. */
    external fun check(config: String): String?

    /** Returns [nativeHandle, localHttpProxyPort]. Throws if the tunnel cannot start. */
    external fun start(config: String): LongArray

    external fun stop(handle: Long): Boolean

    /** Returns handshake age, packet age, traffic counters and last native error. */
    external fun status(handle: Long): String
}

