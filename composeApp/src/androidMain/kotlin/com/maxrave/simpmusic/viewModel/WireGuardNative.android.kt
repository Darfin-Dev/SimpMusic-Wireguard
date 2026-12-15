package com.maxrave.simpmusic.viewModel

import com.maxrave.simpmusic.wireguard.WireGuardNative
import com.maxrave.simpmusic.wireguard.WireGuardProxyState
import com.maxrave.simpmusic.wireguard.WireGuardProxySelector
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private var activeWireGuardHandle: Long? = null
private var activeWireGuardPort: Int? = null
private var activeWireGuardConfig: String? = null
private val wireGuardMutex = Mutex()

actual suspend fun startWireGuardNative(config: String): Int =
    withContext(Dispatchers.IO) {
        wireGuardMutex.withLock {
            if (activeWireGuardHandle != null && activeWireGuardPort != null && activeWireGuardConfig == config) {
                return@withLock activeWireGuardPort!!
            }
            WireGuardProxySelector.install()
            WireGuardProxyState.requireTunnel = true
            activeWireGuardHandle?.let { WireGuardNative.stop(it) }
            activeWireGuardHandle = null
            activeWireGuardPort = null
            activeWireGuardConfig = null
            WireGuardProxyState.localProxyPort = null
            WireGuardNative.check(config)?.let { error(it) }
            val result = WireGuardNative.start(config)
            require(result.size >= 2) { "Native WireGuard returned an invalid result" }
            activeWireGuardHandle = result[0]
            activeWireGuardPort = result[1].toInt()
            activeWireGuardConfig = config
            WireGuardProxyState.localProxyPort = activeWireGuardPort
            // Starting the local proxy and establishing the remote handshake are separate
            // events. Keep the tunnel alive while BoringTun retries its handshake; a slow
            // mobile network must not make the settings switch turn itself back off.
            activeWireGuardPort!!
        }
    }

actual suspend fun stopWireGuardNative() =
    withContext(Dispatchers.IO) {
        wireGuardMutex.withLock {
            activeWireGuardHandle?.let { WireGuardNative.stop(it) }
            activeWireGuardHandle = null
            activeWireGuardPort = null
            activeWireGuardConfig = null
            WireGuardProxyState.localProxyPort = null
            WireGuardProxyState.requireTunnel = false
            WireGuardProxySelector.install()
            Unit
        }
    }


private const val WIREGUARD_KEY_ALIAS = "simpmusic_wireguard_config_v1"

private fun wireGuardSecretKey(): SecretKey {
    val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    (keyStore.getKey(WIREGUARD_KEY_ALIAS, null) as? SecretKey)?.let { return it }
    val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
    generator.init(
        KeyGenParameterSpec.Builder(
            WIREGUARD_KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .build(),
    )
    return generator.generateKey()
}

actual suspend fun protectWireGuardConfig(config: String): String =
    withContext(Dispatchers.IO) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, wireGuardSecretKey())
        val encrypted = cipher.doFinal(config.encodeToByteArray())
        Base64.encodeToString(cipher.iv + encrypted, Base64.NO_WRAP)
    }

actual suspend fun unprotectWireGuardConfig(storedValue: String): String =
    withContext(Dispatchers.IO) {
        val payload = Base64.decode(storedValue, Base64.NO_WRAP)
        require(payload.size > 12) { "Invalid encrypted WireGuard configuration" }
        val iv = payload.copyOfRange(0, 12)
        val encrypted = payload.copyOfRange(12, payload.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, wireGuardSecretKey(), javax.crypto.spec.GCMParameterSpec(128, iv))
        cipher.doFinal(encrypted).decodeToString()
    }

actual fun markWireGuardConnectionPending() {
    WireGuardProxyState.requireTunnel = true
}
