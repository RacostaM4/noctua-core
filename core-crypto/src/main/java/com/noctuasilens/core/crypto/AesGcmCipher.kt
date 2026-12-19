package com.noctuasilens.core.crypto

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Pure-JCA AES-256-GCM cipher with a versioned binary envelope:
 * `[1 byte version = 0x01][12 bytes IV][ciphertext + 16 bytes GCM tag]`.
 */
object AesGcmCipher {

    const val TRANSFORMATION = "AES/GCM/NoPadding"
    const val VERSION_1: Byte = 0x01
    const val IV_LENGTH_BYTES = 12
    const val TAG_LENGTH_BITS = 128
    const val TAG_LENGTH_BYTES = TAG_LENGTH_BITS / 8
    const val KEY_LENGTH_BITS = 256
    const val KEY_LENGTH_BYTES = KEY_LENGTH_BITS / 8
    const val MIN_ENVELOPE_LENGTH = 1 + IV_LENGTH_BYTES + TAG_LENGTH_BYTES

    private val secureRandom = SecureRandom()

    /**
     * Generates a fresh 256-bit AES [SecretKey] using [SecureRandom].
     */
    fun generateKey(): SecretKey {
        val generator = KeyGenerator.getInstance("AES")
        generator.init(KEY_LENGTH_BITS, secureRandom)
        return generator.generateKey()
    }

    /**
     * Encrypts [plaintext] using AES-256-GCM with an optional [aad] and returns the
     * versioned binary envelope.
     */
    fun encrypt(plaintext: ByteArray, key: SecretKey, aad: ByteArray? = null): ByteArray {
        validateKey(key)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        val iv: ByteArray
        if (isKeystoreBackedKey(key)) {
            // AndroidKeyStore keys with randomizedEncryptionRequired=true forbid caller-provided IVs
            // on ENCRYPT_MODE and generate a unique 12-byte IV internally.
            cipher.init(Cipher.ENCRYPT_MODE, key)
            iv = cipher.iv
            require(iv.size == IV_LENGTH_BYTES) {
                "Expected $IV_LENGTH_BYTES-byte IV from Keystore, got ${iv.size}"
            }
        } else {
            iv = ByteArray(IV_LENGTH_BYTES)
            secureRandom.nextBytes(iv)
            val gcmSpec = GCMParameterSpec(TAG_LENGTH_BITS, iv)
            cipher.init(Cipher.ENCRYPT_MODE, key, gcmSpec)
        }

        if (aad != null) {
            cipher.updateAAD(aad)
        }

        val ciphertextWithTag = cipher.doFinal(plaintext)
        val envelope = ByteArray(1 + IV_LENGTH_BYTES + ciphertextWithTag.size)
        envelope[0] = VERSION_1
        System.arraycopy(iv, 0, envelope, 1, IV_LENGTH_BYTES)
        System.arraycopy(ciphertextWithTag, 0, envelope, 1 + IV_LENGTH_BYTES, ciphertextWithTag.size)
        return envelope
    }

    /**
     * Validates and decrypts a versioned AES-256-GCM [envelope] with optional [aad].
     *
     * @throws IllegalArgumentException if [envelope] is truncated or has an unsupported version.
     * @throws javax.crypto.AEADBadTagException if authentication fails due to tampering, wrong key, or AAD mismatch.
     */
    fun decrypt(envelope: ByteArray, key: SecretKey, aad: ByteArray? = null): ByteArray {
        validateKey(key)
        require(envelope.size >= MIN_ENVELOPE_LENGTH) {
            "Malformed envelope: expected at least $MIN_ENVELOPE_LENGTH bytes, got ${envelope.size}"
        }
        require(envelope[0] == VERSION_1) {
            "Unsupported envelope version: 0x${(envelope[0].toInt() and 0xFF).toString(16).padStart(2, '0')}"
        }

        val cipher = Cipher.getInstance(TRANSFORMATION)
        val gcmSpec = GCMParameterSpec(TAG_LENGTH_BITS, envelope, 1, IV_LENGTH_BYTES)
        cipher.init(Cipher.DECRYPT_MODE, key, gcmSpec)

        if (aad != null) {
            cipher.updateAAD(aad)
        }

        val payloadOffset = 1 + IV_LENGTH_BYTES
        val payloadLength = envelope.size - payloadOffset
        return cipher.doFinal(envelope, payloadOffset, payloadLength)
    }

    /**
     * Encrypts UTF-8 [plaintext] and encodes the envelope as URL-safe Base64 without padding.
     */
    fun encryptString(plaintext: String, key: SecretKey, aad: ByteArray? = null): String {
        val plaintextBytes = plaintext.toByteArray(Charsets.UTF_8)
        val envelope = CryptoWipe.useAndWipe(plaintextBytes) { bytes ->
            encrypt(bytes, key, aad)
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(envelope)
    }

    /**
     * Decodes a URL-safe Base64 [encoded] envelope and decrypts the UTF-8 plaintext.
     */
    fun decryptString(encoded: String, key: SecretKey, aad: ByteArray? = null): String {
        val envelope = Base64.getUrlDecoder().decode(encoded)
        val plaintextBytes = decrypt(envelope, key, aad)
        return CryptoWipe.useAndWipe(plaintextBytes) { bytes ->
            String(bytes, Charsets.UTF_8)
        }
    }

    private fun validateKey(key: SecretKey) {
        val encoded = key.encoded
        if (encoded != null) {
            try {
                require(encoded.size == KEY_LENGTH_BYTES) {
                    "AES-256 key must be $KEY_LENGTH_BYTES bytes, got ${encoded.size}"
                }
            } finally {
                CryptoWipe.wipe(encoded)
            }
        }
    }

    private fun isKeystoreBackedKey(key: SecretKey): Boolean {
        return key.encoded == null
    }
}
