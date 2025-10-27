package vc.codeblooded.tenantree.util

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

object BiometricUtil {

    fun canAuthenticate(context: Context): Pair<Boolean, String> {
        val bm = BiometricManager.from(context)
        val allowed = BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL

        return when (bm.canAuthenticate(allowed)) {
            BiometricManager.BIOMETRIC_SUCCESS -> true to "OK"
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> false to "No biometric hardware"
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> false to "Hardware unavailable"
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> false to "Not enrolled"
            else -> false to "Unsupported"
        }
    }

    fun authenticate(
        fragment: Fragment,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(fragment.requireContext())
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }
            override fun onAuthenticationError(code: Int, errString: CharSequence) {
                onError(errString.toString())
            }
            override fun onAuthenticationFailed() = onError("Authentication failed")
        }
        val prompt = BiometricPrompt(fragment, executor, callback)
        val allowed = BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(allowed)
            .setConfirmationRequired(false)
            .build()
        prompt.authenticate(info)
    }
}
