package com.noctuasilens.core.crypto

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * Manages hardware/OS-backed AES-256-GCM keys in `AndroidKeyStore`.
 */
object AndroidKeyStoreProvider {

    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_SIZE_BITS = 256

    /**
     * Returns an existing AES-256-GCM [SecretKey] for [alias], or generates and stores a new one.
     */
    @Synchronized
    fun getOrCreateAesKey(
        alias: String,
        requireUserAuth: Boolean = false,
        authValidityDurationSeconds: Int = 30
    ): SecretKey {
        require(alias.isNotBlank()) { "Keystore alias must not be blank" }

        val keyStore = loadKeyStore()
        if (keyStore.containsAlias(alias)) {
            val existing = keyStore.getKey(alias, null)
            if (existing is SecretKey) {
                return existing
            }
            throw IllegalStateException("Keystore alias '$alias' exists but is not a SecretKey")
        }

        val builder = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(KEY_SIZE_BITS)
            .setRandomizedEncryptionRequired(true)

        if (requireUserAuth) {
            require(authValidityDurationSeconds > 0) {
                "authValidityDurationSeconds must be > 0, got $authValidityDurationSeconds"
            }
            builder.setUserAuthenticationRequired(true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setUserAuthenticationParameters(
                    authValidityDurationSeconds,
                    KeyProperties.AUTH_BIOMETRIC_STRONG or KeyProperties.AUTH_DEVICE_CREDENTIAL
                )
            } else {
                @Suppress("DEPRECATION")
                builder.setUserAuthenticationValidityDurationSeconds(authValidityDurationSeconds)
            }
        }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        keyGenerator.init(builder.build())
        return keyGenerator.generateKey()
    }

    /**
     * Returns `true` if a key exists under [alias] in `AndroidKeyStore`.
     */
    fun hasKey(alias: String): Boolean {
        if (alias.isBlank()) return false
        return loadKeyStore().containsAlias(alias)
    }

    /**
     * Deletes the key under [alias] from `AndroidKeyStore`. Returns `true` if it existed.
     */
    fun deleteKey(alias: String): Boolean {
        if (alias.isBlank()) return false
        val keyStore = loadKeyStore()
        if (!keyStore.containsAlias(alias)) {
            return false
        }
        keyStore.deleteEntry(alias)
        return true
    }

    private fun loadKeyStore(): KeyStore {
        return KeyStore.getInstance(ANDROID_KEYSTORE).apply {
            load(null)
        }
    }
}
