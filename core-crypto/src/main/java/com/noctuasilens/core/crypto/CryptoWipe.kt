package com.noctuasilens.core.crypto

import java.util.Arrays

/**
 * Utilities for explicit zeroing of sensitive byte and char buffers in memory.
 */
object CryptoWipe {

    /**
     * Overwrites every element of [bytes] with `0`. No-op if [bytes] is `null`.
     */
    fun wipe(bytes: ByteArray?) {
        if (bytes != null) {
            Arrays.fill(bytes, 0.toByte())
        }
    }

    /**
     * Overwrites every element of [chars] with `'\u0000'`. No-op if [chars] is `null`.
     */
    fun wipe(chars: CharArray?) {
        if (chars != null) {
            Arrays.fill(chars, '\u0000')
        }
    }

    /**
     * Executes [block] with [secret] and guarantees [secret] is wiped in a `finally` block.
     */
    inline fun <T> useAndWipe(secret: ByteArray, block: (ByteArray) -> T): T {
        return try {
            block(secret)
        } finally {
            wipe(secret)
        }
    }

    /**
     * Executes [block] with [secret] and guarantees [secret] is wiped in a `finally` block.
     */
    inline fun <T> useAndWipe(secret: CharArray, block: (CharArray) -> T): T {
        return try {
            block(secret)
        } finally {
            wipe(secret)
        }
    }
}
