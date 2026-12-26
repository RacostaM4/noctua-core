package com.noctuasilens.core.design.designsystem

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

/**
 * Pure JVM-testable definitions for Noctua's tactile signature waveforms.
 * Every waveform begins and ends at amplitude 0 to prevent residual motor hum.
 */
object NoctuaHapticPatterns {
    const val SECURITY_CONFIRM_PAUSE_MS: Long = 55L
    const val SECURITY_CONFIRM_FIRST_SCALE: Float = 0.5f
    const val SECURITY_CONFIRM_SECOND_SCALE: Float = 1.0f

    val SECURITY_CONFIRM_TIMINGS: LongArray = longArrayOf(0L, 16L, SECURITY_CONFIRM_PAUSE_MS, 22L, 10L)
    val SECURITY_CONFIRM_AMPLITUDES: IntArray = intArrayOf(0, 120, 0, 235, 0)

    val SUBTLE_PRESS_TIMINGS: LongArray = longArrayOf(0L, 10L, 6L)
    val SUBTLE_PRESS_AMPLITUDES: IntArray = intArrayOf(0, 85, 0)

    val CAUTION_TIMINGS: LongArray = longArrayOf(0L, 20L, 40L, 16L, 8L)
    val CAUTION_AMPLITUDES: IntArray = intArrayOf(0, 140, 0, 110, 0)
}

/**
 * Hardware-aware native Android haptic feedback engine for the Noctua Security ecosystem.
 * Respects system haptic settings and degrades cleanly across API levels and motor types.
 */
object NoctuaHaptics {

    fun isSystemHapticsEnabled(context: Context): Boolean {
        return runCatching {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.HAPTIC_FEEDBACK_ENABLED,
                1
            ) != 0
        }.getOrDefault(true)
    }

    /**
     * Noctua signature double-pulse: gentle initial tap (0.5x), discernible 55 ms pause,
     * and firmer confirmation pulse (1.0x). Reserved for verified security milestones.
     */
    fun securityConfirm(context: Context, view: View? = null) {
        if (!isSystemHapticsEnabled(context)) return
        runCatching {
            val vibrator = resolveVibrator(context)
            if (vibrator != null && vibrator.hasVibrator()) {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        vibrator.areAllPrimitivesSupported(
                            VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                            VibrationEffect.Composition.PRIMITIVE_CLICK
                        ) -> {
                        val effect = VibrationEffect.startComposition()
                            .addPrimitive(
                                VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                                NoctuaHapticPatterns.SECURITY_CONFIRM_FIRST_SCALE,
                                0
                            )
                            .addPrimitive(
                                VibrationEffect.Composition.PRIMITIVE_CLICK,
                                NoctuaHapticPatterns.SECURITY_CONFIRM_SECOND_SCALE,
                                NoctuaHapticPatterns.SECURITY_CONFIRM_PAUSE_MS.toInt()
                            )
                            .compose()
                        vibrator.vibrate(effect)
                        return
                    }

                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                        vibrator.areAllPrimitivesSupported(
                            VibrationEffect.Composition.PRIMITIVE_TICK,
                            VibrationEffect.Composition.PRIMITIVE_CLICK
                        ) -> {
                        val effect = VibrationEffect.startComposition()
                            .addPrimitive(
                                VibrationEffect.Composition.PRIMITIVE_TICK,
                                NoctuaHapticPatterns.SECURITY_CONFIRM_FIRST_SCALE,
                                0
                            )
                            .addPrimitive(
                                VibrationEffect.Composition.PRIMITIVE_CLICK,
                                NoctuaHapticPatterns.SECURITY_CONFIRM_SECOND_SCALE,
                                NoctuaHapticPatterns.SECURITY_CONFIRM_PAUSE_MS.toInt()
                            )
                            .compose()
                        vibrator.vibrate(effect)
                        return
                    }

                    vibrator.hasAmplitudeControl() -> {
                        val effect = VibrationEffect.createWaveform(
                            NoctuaHapticPatterns.SECURITY_CONFIRM_TIMINGS,
                            NoctuaHapticPatterns.SECURITY_CONFIRM_AMPLITUDES,
                            -1
                        )
                        vibrator.vibrate(effect)
                        return
                    }
                }
            }

            if (view != null) {
                val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.CONFIRM
                } else {
                    HapticFeedbackConstants.VIRTUAL_KEY
                }
                view.performHapticFeedback(constant)
            } else if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    /**
     * Ultra-light micro-tick for primary interactive controls and segmented switches.
     */
    fun subtlePress(context: Context, view: View? = null) {
        if (!isSystemHapticsEnabled(context)) return
        runCatching {
            val vibrator = resolveVibrator(context)
            if (vibrator != null && vibrator.hasVibrator()) {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_LOW_TICK) -> {
                        val effect = VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.55f, 0)
                            .compose()
                        vibrator.vibrate(effect)
                        return
                    }

                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                        vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK) -> {
                        val effect = VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.45f, 0)
                            .compose()
                        vibrator.vibrate(effect)
                        return
                    }

                    vibrator.hasAmplitudeControl() -> {
                        val effect = VibrationEffect.createWaveform(
                            NoctuaHapticPatterns.SUBTLE_PRESS_TIMINGS,
                            NoctuaHapticPatterns.SUBTLE_PRESS_AMPLITUDES,
                            -1
                        )
                        vibrator.vibrate(effect)
                        return
                    }
                }
            }

            view?.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                ?: vibrator?.takeIf { it.hasVibrator() }
                    ?.vibrate(VibrationEffect.createOneShot(8L, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    /**
     * Discreet, non-aggressive alert pulse for locked states, validation failures, or errors.
     */
    fun caution(context: Context, view: View? = null) {
        if (!isSystemHapticsEnabled(context)) return
        runCatching {
            val vibrator = resolveVibrator(context)
            if (vibrator != null && vibrator.hasVibrator()) {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                        vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK) -> {
                        val effect = VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.65f, 0)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.45f, 40)
                            .compose()
                        vibrator.vibrate(effect)
                        return
                    }

                    vibrator.hasAmplitudeControl() -> {
                        val effect = VibrationEffect.createWaveform(
                            NoctuaHapticPatterns.CAUTION_TIMINGS,
                            NoctuaHapticPatterns.CAUTION_AMPLITUDES,
                            -1
                        )
                        vibrator.vibrate(effect)
                        return
                    }
                }
            }

            if (view != null) {
                val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.REJECT
                } else {
                    HapticFeedbackConstants.LONG_PRESS
                }
                view.performHapticFeedback(constant)
            } else if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createOneShot(20L, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    private fun resolveVibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}

/**
 * Compose-bound wrapper exposing Noctua's 3 signature haptic patterns plus
 * backwards-compatible aliases (`selection`, `tap`, `confirm`).
 */
class NoctuaHapticController(
    private val context: Context,
    private val view: View
) {
    fun securityConfirm() {
        NoctuaHaptics.securityConfirm(context, view)
    }

    fun subtlePress() {
        NoctuaHaptics.subtlePress(context, view)
    }

    fun caution() {
        NoctuaHaptics.caution(context, view)
    }

    fun selection() = subtlePress()

    fun tap() = subtlePress()

    fun confirm() = securityConfirm()
}

@Composable
fun rememberNoctuaHaptics(): NoctuaHapticController {
    val context = LocalContext.current
    val view = LocalView.current
    return remember(context, view) { NoctuaHapticController(context, view) }
}
