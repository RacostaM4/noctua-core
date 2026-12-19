package com.noctuasilens.core.security

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.Window
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import java.util.WeakHashMap

/**
 * Helpers for protecting sensitive UI surfaces from screenshots, screen recording,
 * and recent-apps thumbnails using [WindowManager.LayoutParams.FLAG_SECURE].
 */
object ScreenSecurityHelper {

    private data class SecureWindowState(
        val baselineWasSecure: Boolean,
        var activeCount: Int,
    )

    private val windowLock = Any()
    private val windowStates = WeakHashMap<Window, SecureWindowState>()

    /**
     * Enables or disables [WindowManager.LayoutParams.FLAG_SECURE] on [activity]'s window.
     */
    fun setSecureScreen(activity: Activity, enabled: Boolean) {
        val window = activity.window ?: return
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    internal fun acquireSecureWindow(window: Window) {
        synchronized(windowLock) {
            val existing = windowStates[window]
            if (existing == null) {
                val baselineWasSecure =
                    (window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE) != 0
                windowStates[window] = SecureWindowState(
                    baselineWasSecure = baselineWasSecure,
                    activeCount = 1,
                )
            } else {
                existing.activeCount += 1
            }
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    internal fun releaseSecureWindow(window: Window) {
        synchronized(windowLock) {
            val state = windowStates[window] ?: return
            state.activeCount -= 1
            if (state.activeCount <= 0) {
                windowStates.remove(window)
                if (state.baselineWasSecure) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
        }
    }
}

/**
 * Side effect that enables [WindowManager.LayoutParams.FLAG_SECURE] while this composable
 * is active in the composition and [enabled] is `true`, using per-[Window] reference
 * counting so overlapping composables never prematurely clear the flag, and restoring
 * the baseline window flag state when the last active effect is disposed.
 */
@Composable
fun SecureScreenEffect(enabled: Boolean = true) {
    val context = LocalContext.current
    val activity = context.findActivity()

    DisposableEffect(activity, enabled) {
        val window = activity?.window
        if (window == null || !enabled) {
            return@DisposableEffect onDispose {}
        }
        ScreenSecurityHelper.acquireSecureWindow(window)
        onDispose {
            ScreenSecurityHelper.releaseSecureWindow(window)
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> {
        val base = baseContext
        if (base == null || base === this) null else base.findActivity()
    }
    else -> null
}
