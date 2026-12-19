package com.noctuasilens.core.crypto

import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.crypto.AEADBadTagException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PassphraseKeyDerivationTest {

    @Test
    fun deriveKey_isDeterministicForSamePassphraseAndSalt() {
        val passphrase = "correct-horse-battery-staple".toCharArray()
        val salt = PassphraseKeyDerivation.generateSalt()

        val key1 = PassphraseKeyDerivation.deriveKey(passphrase, salt, PassphraseKeyDerivation.MIN_ITERATIONS)
        val key2 = PassphraseKeyDerivation.deriveKey(passphrase, salt, PassphraseKeyDerivation.MIN_ITERATIONS)

        assertArrayEquals(key1.encoded, key2.encoded)
    }

    @Test
    fun deriveKey_producesDifferentKeysForDifferentSalts() {
        val passphrase = "correct-horse-battery-staple".toCharArray()
        val salt1 = PassphraseKeyDerivation.generateSalt()
        val salt2 = PassphraseKeyDerivation.generateSalt()

        val key1 = PassphraseKeyDerivation.deriveKey(passphrase, salt1, PassphraseKeyDerivation.MIN_ITERATIONS)
        val key2 = PassphraseKeyDerivation.deriveKey(passphrase, salt2, PassphraseKeyDerivation.MIN_ITERATIONS)

        assertFalse(key1.encoded.contentEquals(key2.encoded))
    }

    @Test
    fun encryptAndDecryptWithPassphrase_roundTripSucceeds() {
        val passphrase = "Noctua-Passphrase-2026!".toCharArray()
        val plaintext = "Encrypted backup payload".toByteArray(Charsets.UTF_8)
        val aad = "backup:v1".toByteArray(Charsets.UTF_8)

        val backup = PassphraseKeyDerivation.encryptWithPassphrase(plaintext, passphrase, aad)
        val decrypted = PassphraseKeyDerivation.decryptWithPassphrase(backup, passphrase, aad)

        assertArrayEquals(plaintext, decrypted)
    }

    @Test(expected = AEADBadTagException::class)
    fun decryptWithPassphrase_wrongPassphrase_throwsAEADBadTagException() {
        val passphrase = "right-passphrase".toCharArray()
        val wrongPassphrase = "wrong-passphrase".toCharArray()
        val plaintext = "vault-backup".toByteArray(Charsets.UTF_8)

        val backup = PassphraseKeyDerivation.encryptWithPassphrase(plaintext, passphrase)
        PassphraseKeyDerivation.decryptWithPassphrase(backup, wrongPassphrase)
    }

    @Test(expected = IllegalArgumentException::class)
    fun deriveKey_rejectsWeakIterationCount() {
        val passphrase = "passphrase".toCharArray()
        val salt = PassphraseKeyDerivation.generateSalt()

        PassphraseKeyDerivation.deriveKey(passphrase, salt, PassphraseKeyDerivation.MIN_ITERATIONS - 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun deriveKey_rejectsExcessiveIterationCount() {
        val passphrase = "passphrase".toCharArray()
        val salt = PassphraseKeyDerivation.generateSalt()

        PassphraseKeyDerivation.deriveKey(passphrase, salt, PassphraseKeyDerivation.MAX_ITERATIONS + 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun decryptWithPassphrase_rejectsExcessiveHeaderIterationCount() {
        val passphrase = "passphrase".toCharArray()
        val backup = PassphraseKeyDerivation.encryptWithPassphrase(
            "payload".toByteArray(Charsets.UTF_8),
            passphrase
        )
        // Overwrite the 4-byte big-endian iteration count (offset 17) with MAX_ITERATIONS + 1
        ByteBuffer.wrap(backup, 1 + PassphraseKeyDerivation.SALT_LENGTH_BYTES, Int.SIZE_BYTES)
            .order(ByteOrder.BIG_ENDIAN)
            .putInt(PassphraseKeyDerivation.MAX_ITERATIONS + 1)

        PassphraseKeyDerivation.decryptWithPassphrase(backup, passphrase)
    }
}
