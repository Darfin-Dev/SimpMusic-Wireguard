package com.maxrave.simpmusic.wireguard

import java.io.IOException
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.ProxySelector
import java.net.SocketAddress
import java.net.URI

/** Runtime endpoint published by the native WireGuard local HTTP proxy. */
object WireGuardProxyState {
    @Volatile
    var localProxyPort: Int? = null

    @Volatile
    var requireTunnel: Boolean = false
}

/**
 * A dynamic selector installed only in the SimpMusic Android process. It routes HTTP(S) TCP
 * connections through the Glitch local proxy while the tunnel is active, and returns DIRECT
 * after disconnect. Other Android applications run in separate processes and are untouched.
 */
class WireGuardProxySelector private constructor() : ProxySelector() {
    companion object {
        /** One selector instance shared by all clients created in this app process. */
        val instance: WireGuardProxySelector by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
            WireGuardProxySelector()
        }

        fun install() {
            ProxySelector.setDefault(instance)
        }
    }
    override fun select(uri: URI): List<Proxy> {
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") return listOf(Proxy.NO_PROXY)
        val host = uri.host?.lowercase().orEmpty()
        if (host == "localhost" || host == "127.0.0.1" || host == "::1") {
            return listOf(Proxy.NO_PROXY)
        }
        val port = WireGuardProxyState.localProxyPort?.takeIf { it in 1..65535 }
        if (port == null && !WireGuardProxyState.requireTunnel) return listOf(Proxy.NO_PROXY)
        // While a tunnel is required but still starting, deliberately fail closed instead of
        // leaking requests directly over the user's ordinary connection.
        return listOf(Proxy(Proxy.Type.HTTP, InetSocketAddress("127.0.0.1", port ?: 1)))
    }

    override fun connectFailed(uri: URI?, socketAddress: SocketAddress?, error: IOException?) {
        // Fail closed: do not silently retry a failed tunnel request directly.
    }
}
