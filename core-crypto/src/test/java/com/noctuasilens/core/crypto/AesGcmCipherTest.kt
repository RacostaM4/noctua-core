package com.noctuasilens.core.crypto

import javax.crypto.AEADBadTagException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class AesGcmCipherTest {

    @Test
    fun roundTripBytes_succeedsForEmptyAndNonEmptyPayloads() {
        val key = AesGcmCipher.generateKey()
        val payloads = listOf(
            ByteArray(0),
            byteArrayOf(0x42),
            "Noctua Security AES-256-GCM payload".toByteArray(Charsets.UTF_8),
            ByteArray(4096) { (it % 251).toByte() }
        )

        for (plaintext in payloads) {
            val envelope = AesGcmCipher.encrypt(plaintext, key)
            assertEquals(AesGcmCipher.VERSION_1, envelope[0])
            assertEquals(AesGcmCipher.MIN_ENVELOPE_LENGTH + plaintext.size, envelope.size)

            val decrypted = AesGcmCipher.decrypt(envelope, key)
            assertArrayEquals(plaintext, decrypted)
        }
    }

    @Test
    fun roundTripStrings_succeedsWithUtf8() {
        val key = AesGcmCipher.generateKey()
        val original = "Centinela · Bóveda Noctua 🔐 — Coahuila, México"

        val encoded = AesGcmCipher.encryptString(original, key)
        assertFalse(encoded.contains("+"))
        assertFalse(encoded.contains("/"))
        assertFalse(encoded.contains("="))

        val decoded = AesGcmCipher.decryptString(encoded, key)
        assertEquals(original, decoded)
    }

    @Test
    fun encrypt_producesUniqueIvAcrossIdenticalPlaintexts() {
        val key = AesGcmCipher.generateKey()
        val plaintext = "identical-secret".toByteArray(Charsets.UTF_8)

        val envelope1 = AesGcmCipher.encrypt(plaintext, key)
        val envelope2 = AesGcmCipher.encrypt(plaintext, key)

        val iv1 = envelope1.copyOfRange(1, 1 + AesGcmCipher.IV_LENGTH_BYTES)
        val iv2 = envelope2.copyOfRange(1, 1 + AesGcmCipher.IV_LENGTH_BYTES)

        assertFalse(iv1.contentEquals(iv2))
        assertFalse(envelope1.contentEquals(envelope2))
    }

    @Test(expected = AEADBadTagException::class)
    fun decrypt_tamperedCiphertext_throwsAEADBadTagException() {
        val key = AesGcmCipher.generateKey()
        val envelope = AesGcmCipher.encrypt("sensitive-record".toByteArray(Charsets.UTF_8), key)
        val lastIndex = envelope.lastIndex
        envelope[lastIndex] = (envelope[lastIndex].toInt() xor 0x01).toByte()

        AesGcmCipher.decrypt(envelope, key)
    }

    @Test(expected = AEADBadTagException::class)
    fun decrypt_wrongKey_throwsAEADBadTagException() {
        val key1 = AesGcmCipher.generateKey()
        val key2 = AesGcmCipher.generateKey()
        val envelope = AesGcmCipher.encrypt("secret".toByteArray(Charsets.UTF_8), key1)

        AesGcmCipher.decrypt(envelope, key2)
    }

    @Test
    fun decrypt_aadMatchSucceedsAndMismatchThrowsAEADBadTagException() {
        val key = AesGcmCipher.generateKey()
        val plaintext = "note-body".toByteArray(Charsets.UTF_8)
        val aad = "note-id:42".toByteArray(Charsets.UTF_8)
        val wrongAad = "note-id:99".toByteArray(Charsets.UTF_8)

        val envelope = AesGcmCipher.encrypt(plaintext, key, aad)
        assertArrayEquals(plaintext, AesGcmCipher.decrypt(envelope, key, aad))

        try {
            AesGcmCipher.decrypt(envelope, key, wrongAad)
            fail("Expected AEADBadTagException on AAD mismatch")
        } catch (_: AEADBadTagException) {
            // Expected
        }

        try {
            AesGcmCipher.decrypt(envelope, key, null)
            fail("Expected AEADBadTagException when AAD is omitted")
        } catch (_: AEADBadTagException) {
            // Expected
        }
    }

    @Test
    fun decrypt_truncatedOrWrongVersionEnvelope_throwsIllegalArgumentException() {
        val key = AesGcmCipher.generateKey()
        val validEnvelope = AesGcmCipher.encrypt("abc".toByteArray(Charsets.UTF_8), key)

        val truncated = validEnvelope.copyOf(AesGcmCipher.MIN_ENVELOPE_LENGTH - 1)
        try {
            AesGcmCipher.decrypt(truncated, key)
            fail("Expected IllegalArgumentException for truncated envelope")
        } catch (_: IllegalArgumentException) {
            // Expected
        }

        val wrongVersion = validEnvelope.copyOf()
        wrongVersion[0] = 0x02
        try {
            AesGcmCipher.decrypt(wrongVersion, key)
            fail("Expected IllegalArgumentException for unsupported version")
        } catch (_: IllegalArgumentException) {
            // Expected
        }
    }

    @Test
    fun cryptoWipe_zeroesArraysAndUseAndWipeCleansUpOnException() {
        val bytes = byteArrayOf(1, 2, 3, 4, 5)
        CryptoWipe.wipe(bytes)
        assertTrue(bytes.all { it == 0.toByte() })

        val chars = charArrayOf('s', 'e', 'c', 'r', 'e', 't')
        CryptoWipe.wipe(chars)
        assertTrue(chars.all { it == '\u0000' })

        CryptoWipe.wipe(null as ByteArray?)
        CryptoWipe.wipe(null as CharArray?)

        val secretBytes = byteArrayOf(9, 8, 7)
        try {
            CryptoWipe.useAndWipe(secretBytes) {
                throw IllegalStateException("boom")
            }
            fail("Expected IllegalStateException")
        } catch (_: IllegalStateException) {
            assertTrue(secretBytes.all { it == 0.toByte() })
        }

        val secretChars = charArrayOf('p', 'i', 'n')
        val result = CryptoWipe.useAndWipe(secretChars) { arr ->
            String(arr)
        }
        assertEquals("pin", result)
        assertTrue(secretChars.all { it == '\u0000' })
    }
}
