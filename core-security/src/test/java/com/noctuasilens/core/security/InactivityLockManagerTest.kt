package com.noctuasilens.core.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InactivityLockManagerTest {

    @Test
    fun startsLockedByDefault() {
        var now = 1_000L
        val manager = InactivityLockManager(clockMs = { now })

        assertTrue(manager.isLocked)
        assertTrue(manager.shouldLockNow())
        assertTrue(manager.onForeground())
    }

    @Test
    fun startsUnlockedWhenStartLockedIsFalse() {
        var now = 1_000L
        val manager = InactivityLockManager(
            timeoutMs = 60_000L,
            startLocked = false,
            clockMs = { now },
        )

        assertFalse(manager.isLocked)
        assertFalse(manager.shouldLockNow())
    }

    @Test
    fun unlocksCleanly() {
        var now = 1_000L
        val manager = InactivityLockManager(
            timeoutMs = 60_000L,
            startLocked = true,
            clockMs = { now },
        )

        assertTrue(manager.isLocked)
        manager.unlock()

        assertFalse(manager.isLocked)
        assertFalse(manager.shouldLockNow())
    }

    @Test
    fun staysUnlockedWhenBackgroundDurationBelowTimeout() {
        var now = 10_000L
        val manager = InactivityLockManager(
            timeoutMs = 60_000L,
            clockMs = { now },
        )
        manager.unlock()

        now += 50_000L
        manager.onBackground()
        now += 59_999L

        assertFalse(manager.onForeground())
        assertFalse(manager.isLocked)
    }

    @Test
    fun locksWhenBackgroundDurationEqualsTimeout() {
        var now = 10_000L
        val manager = InactivityLockManager(
            timeoutMs = 60_000L,
            clockMs = { now },
        )
        manager.unlock()

        manager.onBackground()
        now += 60_000L

        assertTrue(manager.onForeground())
        assertTrue(manager.isLocked)
    }

    @Test
    fun locksWhenBackgroundDurationExceedsTimeout() {
        var now = 10_000L
        val manager = InactivityLockManager(
            timeoutMs = 60_000L,
            clockMs = { now },
        )
        manager.unlock()

        manager.onBackground()
        now += 90_000L

        assertTrue(manager.onForeground())
        assertTrue(manager.isLocked)
    }

    @Test
    fun zeroTimeoutLocksImmediatelyOnBackground() {
        var now = 10_000L
        val manager = InactivityLockManager(
            timeoutMs = 0L,
            clockMs = { now },
        )
        manager.unlock()
        assertFalse(manager.isLocked)
        assertFalse(manager.shouldLockNow())

        manager.onBackground()

        assertTrue(manager.isLocked)
        assertTrue(manager.onForeground())
    }

    @Test
    fun lockNowLocksImmediately() {
        var now = 10_000L
        val manager = InactivityLockManager(
            timeoutMs = 60_000L,
            clockMs = { now },
        )
        manager.unlock()
        assertFalse(manager.isLocked)

        manager.lockNow()

        assertTrue(manager.isLocked)
        assertTrue(manager.shouldLockNow())
        assertTrue(manager.onForeground())
    }

    @Test
    fun negativeClockSkewDuringBackgroundFailsClosed() {
        var now = 50_000L
        val manager = InactivityLockManager(
            timeoutMs = 60_000L,
            clockMs = { now },
        )
        manager.unlock()

        manager.onBackground()
        now = 49_999L

        assertTrue(manager.onForeground())
        assertTrue(manager.isLocked)
    }

    @Test
    fun negativeClockSkewBeforeBackgroundFailsClosed() {
        var now = 50_000L
        val manager = InactivityLockManager(
            timeoutMs = 60_000L,
            clockMs = { now },
        )
        manager.unlock()

        now = 40_000L
        assertTrue(manager.shouldLockNow())

        manager.onBackground()
        assertTrue(manager.isLocked)
        assertTrue(manager.onForeground())
    }

    @Test
    fun onUserInteractionResetsInactivityTimer() {
        var now = 0L
        val manager = InactivityLockManager(
            timeoutMs = 60_000L,
            clockMs = { now },
        )
        manager.unlock()

        now = 50_000L
        assertFalse(manager.shouldLockNow())
        manager.onUserInteraction()

        now = 109_999L
        assertFalse(manager.shouldLockNow())

        now = 110_000L
        assertTrue(manager.shouldLockNow())
    }

    @Test
    fun onUserInteractionDoesNotUnlockWhenLocked() {
        var now = 0L
        val manager = InactivityLockManager(
            timeoutMs = 60_000L,
            startLocked = true,
            clockMs = { now },
        )

        now = 5_000L
        manager.onUserInteraction()

        assertTrue(manager.isLocked)
    }

    @Test
    fun onUserInteractionFailsClosedOnceForegroundInactivityReachesTimeout() {
        var now = 1_000L
        val manager = InactivityLockManager(
            timeoutMs = 60_000L,
            clockMs = { now },
        )
        manager.unlock()

        now += 60_000L
        manager.onUserInteraction()

        assertTrue(manager.isLocked)
        assertTrue(manager.shouldLockNow())
    }

    @Test
    fun onBackgroundAndQuickForegroundFailsClosedOnceForegroundInactivityReachesTimeout() {
        var now = 1_000L
        val manager = InactivityLockManager(
            timeoutMs = 60_000L,
            clockMs = { now },
        )
        manager.unlock()

        now += 60_000L
        manager.onBackground()

        assertTrue(manager.isLocked)

        now += 1_000L
        assertTrue(manager.onForeground())
        assertTrue(manager.isLocked)
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeTimeoutIsRejected() {
        InactivityLockManager(timeoutMs = -1L)
    }
}
