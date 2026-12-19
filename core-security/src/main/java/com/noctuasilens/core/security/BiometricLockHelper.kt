package com.noctuasilens.core.security

import android.content.Context
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Device capability state for strong biometric or device credential authentication.
 */
enum class BiometricCapability {
    AVAILABLE,
    NONE_ENROLLED,
    UNAVAILABLE,
}

/**
 * Outcome of a [BiometricLockHelper.authenticate] prompt invocation.
 */
sealed class AuthResult {
    data object Success : AuthResult()
    data object Cancelled : AuthResult()
    data class Error(val code: Int, val message: String) : AuthResult()
}

/**
 * Wrapper around [BiometricManager] and [BiometricPrompt] supporting device biometrics
 * with automatic fallback to device credential (PIN, pattern, or password).
 */
object BiometricLockHelper {

    private fun allowedAuthenticators(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        } else {
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        }

    /**
     * Checks whether biometric or device credential authentication is ready on this device.
     */
    fun checkCapability(context: Context): BiometricCapability {
        return when (BiometricManager.from(context).canAuthenticate(allowedAuthenticators())) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricCapability.AVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricCapability.NONE_ENROLLED
            else -> BiometricCapability.UNAVAILABLE
        }
    }

    /**
     * Launches the system authentication prompt for [activity].
     *
     * Reports [AuthResult.Cancelled] on user cancellation / negative button, and cleanly reports
     * [AuthResult.Error] without throwing if no compatible authenticator is available.
     */
    fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        onResult: (AuthResult) -> Unit,
    ) {
        val authenticators = allowedAuthenticators()
        val status = BiometricManager.from(activity).canAuthenticate(authenticators)
        if (status != BiometricManager.BIOMETRIC_SUCCESS) {
            val message = if (status == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED) {
                "No biometric or device credential enrolled"
            } else {
                "Biometric or device credential authentication unavailable"
            }
            onResult(AuthResult.Error(status, message))
            return
        }

        val executor = ContextCompat.getMainExecutor(activity)
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onResult(AuthResult.Success)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                when (errorCode) {
                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                    -> onResult(AuthResult.Cancelled)
                    else -> onResult(AuthResult.Error(errorCode, errString.toString()))
                }
            }
        }

        try {
            val prompt = BiometricPrompt(activity, executor, callback)
            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle(title)
                .apply {
                    if (subtitle.isNotEmpty()) {
                        setSubtitle(subtitle)
                    }
                }
                .setAllowedAuthenticators(authenticators)
                .build()
            prompt.authenticate(promptInfo)
        } catch (e: Exception) {
            onResult(
                AuthResult.Error(
                    BiometricPrompt.ERROR_HW_UNAVAILABLE,
                    e.message ?: "Biometric authentication failed to start",
                ),
            )
        }
    }
}
