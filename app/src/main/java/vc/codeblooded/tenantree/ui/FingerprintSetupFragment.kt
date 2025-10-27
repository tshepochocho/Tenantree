package vc.codeblooded.tenantree.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.util.Prefs
import java.util.concurrent.Executor

class FingerprintSetupFragment : Fragment() {

    private lateinit var btnEnable: MaterialButton
    private lateinit var btnSkip: MaterialButton
    private lateinit var executor: Executor

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_fingerprint_setup, container, false)

    override fun onResume() {
        super.onResume()
        // Bars styling
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        btnEnable = view.findViewById(R.id.btnEnable)
        btnSkip   = view.findViewById(R.id.btnSkip)
        executor  = ContextCompat.getMainExecutor(requireContext())


        view.findViewById<View>(R.id.rowUseFace)?.setOnClickListener {
            safeNavigate(R.id.action_fingerprint_to_biometric)
        }
        view.findViewById<View>(R.id.tvUseFaceInstead)?.setOnClickListener {
            safeNavigate(R.id.action_fingerprint_to_biometric)
        }


        btnSkip.setOnClickListener {
            saveBiometricEnabled(false)
            Toast.makeText(requireContext(), "You can enable biometrics later in Settings", Toast.LENGTH_SHORT).show()
            safeNavigate(R.id.action_fingerprint_skip_to_login)
        }

        btnEnable.setOnClickListener { enableFingerprint() }
    }

    private fun enableFingerprint() {

        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG

        when (BiometricManager.from(requireContext()).canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> showPrompt(authenticators)

            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val intent = Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                        putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED, authenticators)
                    }
                    startActivity(intent)
                } else {
                    Toast.makeText(
                        requireContext(),
                        "No biometrics enrolled. Please add a fingerprint in Settings.",
                        Toast.LENGTH_LONG
                    ).show()
                    startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                }
            }

            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                Toast.makeText(
                    requireContext(),
                    "Biometric hardware unavailable on this device.",
                    Toast.LENGTH_LONG
                ).show()
            }

            else -> Toast.makeText(requireContext(), "Biometrics not available.", Toast.LENGTH_LONG).show()
        }
    }

    private fun showPrompt(authenticators: Int) {
        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Enable Fingerprint")
            .setSubtitle("Confirm your identity to enable quick sign-in")
            .setConfirmationRequired(false)


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(authenticators)
        } else {

            builder.setNegativeButtonText(getString(android.R.string.cancel))
        }

        val promptInfo = builder.build()

        val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                saveBiometricEnabled(true)
                Toast.makeText(requireContext(), "Biometrics enabled", Toast.LENGTH_SHORT).show()

                safeNavigate(R.id.action_fingerprint_to_admin)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                Toast.makeText(requireContext(), errString, Toast.LENGTH_SHORT).show()
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                Toast.makeText(requireContext(), "Authentication failed", Toast.LENGTH_SHORT).show()
            }
        })

        prompt.authenticate(promptInfo)
    }


    private fun safeNavigate(actionId: Int) {
        runCatching { findNavController().navigate(actionId) }
            .onFailure { /* swallow for demo safety */ }

        btnEnable.isEnabled = false
        btnEnable.postDelayed({ btnEnable.isEnabled = true }, 500)
        btnSkip.isEnabled = false
        btnSkip.postDelayed({ btnSkip.isEnabled = true }, 500)
    }


    private fun saveBiometricEnabled(enabled: Boolean) {
        Prefs(requireContext()).biometricEnabled = enabled
    }
}
