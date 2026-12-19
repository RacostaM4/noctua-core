package com.noctuasilens.core.crypto

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.SecureRandom
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * PBKDF2-HMAC-SHA256 key derivation and portable passphrase-encrypted backup envelope helper.
 */
object PassphraseKeyDerivation {

    const val ALGORITHM = "PBKDF2WithHmacSHA256"
    const val DEFAULT_ITERATIONS = 310_000
    const val MIN_ITERATIONS = 100_000
    const val MAX_ITERATIONS: Int = 5_000_000
    const val SALT_LENGTH_BYTES = 16
    const val KEY_LENGTH_BITS = 256

    private const val BACKUP_VERSION_1: Byte = 0x01
    private const val BACKUP_HEADER_LENGTH = 1 + SALT_LENGTH_BYTES + Int.SIZE_BYTES
    private const val MIN_BACKUP_LENGTH = BACKUP_HEADER_LENGTH + AesGcmCipher.MIN_ENVELOPE_LENGTH

    private val secureRandom = SecureRandom()

    /**
     * Generates a cryptographically random 16-byte salt.
     */
    fun generateSalt(): ByteArray {
        return ByteArray(SALT_LENGTH_BYTES).also { secureRandom.nextBytes(it) }
    }

    /**
     * Derives a 256-bit AES [SecretKey] from [passphrase] and [salt] using PBKDF2-HMAC-SHA256.
     */
    fun deriveKey(
        passphrase: CharArray,
        salt: ByteArray,
        iterations: Int = DEFAULT_ITERATIONS
    ): SecretKey {
        val rawKey = deriveRawKeyBytes(passphrase, salt, iterations)
        return CryptoWipe.useAndWipe(rawKey) { keyBytes ->
            SecretKeySpec(keyBytes, "AES")
        }
    }

    /**
     * Encrypts [plaintext] into a portable backup envelope:
     * `[1B version=0x01][16B salt][4B iterations big-endian][AesGcm envelope]`.
     */
    fun encryptWithPassphrase(
        plaintext: ByteArray,
        passphrase: CharArray,
        aad: ByteArray? = null,
        iterations: Int = DEFAULT_ITERATIONS
    ): ByteArray {
        val salt = generateSalt()
        val rawKey = deriveRawKeyBytes(passphrase, salt, iterations)
        val gcmEnvelope = CryptoWipe.useAndWipe(rawKey) { keyBytes ->
            val key = SecretKeySpec(keyBytes, "AES")
            AesGcmCipher.encrypt(plaintext, key, aad)
        }

        val result = ByteArray(BACKUP_HEADER_LENGTH + gcmEnvelope.size)
        ByteBuffer.wrap(result).order(ByteOrder.BIG_ENDIAN).apply {
            put(BACKUP_VERSION_1)
            put(salt)
            putInt(iterations)
        }
        System.arraycopy(gcmEnvelope, 0, result, BACKUP_HEADER_LENGTH, gcmEnvelope.size)
        return result
    }

    /**
     * Decrypts a portable backup envelope created by [encryptWithPassphrase].
     *
     * @throws IllegalArgumentException if [backup] is malformed or specifies iterations outside [MIN_ITERATIONS]..[MAX_ITERATIONS].
     * @throws javax.crypto.AEADBadTagException if [passphrase] is wrong or [backup]/[aad] was tampered with.
     */
    fun decryptWithPassphrase(
        backup: ByteArray,
        passphrase: CharArray,
        aad: ByteArray? = null
    ): ByteArray {
        require(passphrase.isNotEmpty()) { "Passphrase must not be empty" }
        require(backup.size >= MIN_BACKUP_LENGTH) {
            "Malformed backup envelope: expected at least $MIN_BACKUP_LENGTH bytes, got ${backup.size}"
        }
        require(backup[0] == BACKUP_VERSION_1) {
            "Unsupported backup envelope version: 0x${(backup[0].toInt() and 0xFF).toString(16).padStart(2, '0')}"
        }

        val salt = backup.copyOfRange(1, 1 + SALT_LENGTH_BYTES)
        val iterations = ByteBuffer.wrap(backup, 1 + SALT_LENGTH_BYTES, Int.SIZE_BYTES)
            .order(ByteOrder.BIG_ENDIAN)
            .int
        require(iterations in MIN_ITERATIONS..MAX_ITERATIONS) {
            "Iterations must be in $MIN_ITERATIONS..$MAX_ITERATIONS, got $iterations"
        }

        val gcmEnvelope = backup.copyOfRange(BACKUP_HEADER_LENGTH, backup.size)
        val rawKey = deriveRawKeyBytes(passphrase, salt, iterations)
        return CryptoWipe.useAndWipe(rawKey) { keyBytes ->
            val key = SecretKeySpec(keyBytes, "AES")
            AesGcmCipher.decrypt(gcmEnvelope, key, aad)
        }
    }

    private fun deriveRawKeyBytes(
        passphrase: CharArray,
        salt: ByteArray,
        iterations: Int
    ): ByteArray {
        require(passphrase.isNotEmpty()) { "Passphrase must not be empty" }
        require(salt.size >= SALT_LENGTH_BYTES) {
            "Salt must be at least $SALT_LENGTH_BYTES bytes, got ${salt.size}"
        }
        require(iterations in MIN_ITERATIONS..MAX_ITERATIONS) {
            "Iterations must be in $MIN_ITERATIONS..$MAX_ITERATIONS, got $iterations"
        }

        val spec = PBEKeySpec(passphrase, salt, iterations, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
