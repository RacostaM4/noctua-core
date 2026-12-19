package com.noctuasilens.core.security

import android.os.SystemClock

/**
 * Pure, deterministic, thread-safe inactivity and background auto-lock state machine.
 *
 * Uses a monotonic clock ([clockMs]) to track foreground inactivity and background duration.
 * Fails closed (locks) if negative clock skew is detected.
 *
 * @param timeoutMs Elapsed milliseconds before locking. `0L` locks immediately on background.
 * @param startLocked Whether the session starts in the locked state.
 * @param clockMs Monotonic millisecond clock provider; defaults to [SystemClock.elapsedRealtime].
 */
class InactivityLockManager(
    val timeoutMs: Long = DEFAULT_TIMEOUT_MS,
    startLocked: Boolean = true,
    private val clockMs: () -> Long = { SystemClock.elapsedRealtime() },
) {
    init {
        require(timeoutMs >= 0L) { "timeoutMs must be non-negative, got $timeoutMs" }
    }

    private val lock = Any()

    @Volatile
    var isLocked: Boolean = startLocked
        private set

    private var lastActiveAtMs: Long = if (startLocked) 0L else clockMs()
    private var backgroundedAtMs: Long? = null

    /**
     * Marks the session as unlocked and resets the inactivity timer to the current clock time.
     */
    fun unlock() {
        synchronized(lock) {
            isLocked = false
            lastActiveAtMs = clockMs()
            backgroundedAtMs = null
        }
    }

    /**
     * Immediately locks the session.
     */
    fun lockNow() {
        synchronized(lock) {
            isLocked = true
            backgroundedAtMs = null
        }
    }

    /**
     * Resets the foreground inactivity timer when the session is unlocked.
     * Fails closed if negative clock skew or foreground timeout expiry is detected.
     * Has no effect while locked.
     */
    fun onUserInteraction() {
        synchronized(lock) {
            if (isLocked) return
            val now = clockMs()
            if (isForegroundExpiredOrSkewed(now)) {
                isLocked = true
                backgroundedAtMs = null
                return
            }
            lastActiveAtMs = now
        }
    }

    /**
     * Records transition to background. Locks immediately when [timeoutMs] is `0L`,
     * when foreground inactivity has already reached [timeoutMs], or if negative clock
     * skew is detected.
     */
    fun onBackground() {
        synchronized(lock) {
            if (isLocked) {
                backgroundedAtMs = null
                return
            }
            if (timeoutMs == 0L) {
                isLocked = true
                backgroundedAtMs = null
                return
            }
            val now = clockMs()
            if (isForegroundExpiredOrSkewed(now)) {
                isLocked = true
                backgroundedAtMs = null
                return
            }
            backgroundedAtMs = now
        }
    }

    /**
     * Evaluates transition back to foreground.
     *
     * @return `true` if the session is now locked (already locked, elapsed time >= [timeoutMs],
     * or negative clock skew detected), `false` if the session remains unlocked.
     */
    fun onForeground(): Boolean {
        synchronized(lock) {
            if (isLocked) {
                backgroundedAtMs = null
                return true
            }
            val now = clockMs()
            val refMs = backgroundedAtMs ?: lastActiveAtMs
            backgroundedAtMs = null
            val elapsed = now - refMs
            if (elapsed < 0L || elapsed >= timeoutMs) {
                isLocked = true
                return true
            }
            lastActiveAtMs = now
            return false
        }
    }

    /**
     * Returns `true` if the session is currently locked, has reached [timeoutMs] of inactivity
     * or background time, or experienced negative clock skew.
     */
    fun shouldLockNow(): Boolean {
        synchronized(lock) {
            if (isLocked) return true
            val now = clockMs()
            val bgAt = backgroundedAtMs
            if (bgAt != null) {
                val bgElapsed = now - bgAt
                if (bgElapsed < 0L || bgElapsed >= timeoutMs) return true
            }
            return isForegroundExpiredOrSkewed(now)
        }
    }

    private fun isForegroundExpiredOrSkewed(now: Long): Boolean {
        val activeElapsed = now - lastActiveAtMs
        if (activeElapsed < 0L) return true
        if (timeoutMs == 0L) return false
        return activeElapsed >= timeoutMs
    }

    companion object {
        const val DEFAULT_TIMEOUT_MS: Long = 60_000L
    }
}
