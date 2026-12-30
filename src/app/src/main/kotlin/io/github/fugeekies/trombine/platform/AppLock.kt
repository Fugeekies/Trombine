package io.github.fugeekies.trombine.platform

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import io.github.fugeekies.trombine.R

private const val METHODS = BIOMETRIC_WEAK or DEVICE_CREDENTIAL

/** Fingerprint, face or code of the phone. */
object AppLock {
    /** False when the phone has no code: there is nothing to ask for. */
    fun available(context: Context): Boolean =
        BiometricManager.from(context).canAuthenticate(METHODS) == BiometricManager.BIOMETRIC_SUCCESS

    fun ask(activity: FragmentActivity, onEnd: () -> Unit, onSuccess: () -> Unit) {
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onEnd()
                onSuccess()
            }

            // Given up or refused: the lock screen keeps its button.
            override fun onAuthenticationError(code: Int, message: CharSequence) = onEnd()
        }
        val info = BiometricPrompt.PromptInfo.Builder().setTitle(activity.getString(R.string.app_name))
            .setSubtitle(activity.getString(R.string.unlock_prompt)).setAllowedAuthenticators(METHODS).build()
        BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), callback).authenticate(info)
    }
}
