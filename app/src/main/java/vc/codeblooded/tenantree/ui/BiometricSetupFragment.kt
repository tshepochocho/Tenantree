package vc.codeblooded.tenantree.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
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

class BiometricSetupFragment : Fragment() {

    private lateinit var btnEnable: MaterialButton
    private lateinit var btnSkip: MaterialButton
    private lateinit var executor: Executor


    private val enrollLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {

        handleEnable()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_biometric_setup, container, false)

    override fun onResume() {
        super.onResume()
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


        view.findViewById<View>(R.id.rowUseFingerprint)?.setOnClickListener {
            safeNavigate(R.id.action_biometric_to_fingerprint)
        }
        view.findViewById<View>(R.id.tvUseFingerprintInstead)?.setOnClickListener {
            safeNavigate(R.id.action_biometric_to_fingerprint)
        }

        btnSkip.setOnClickListener {
            saveBiometricEnabled(false)
            Toast.makeText(requireContext(), "You can enable biometrics later in Settings", Toast.LENGTH_SHORT).show()
            safeNavigate(R.id.action_biometric_skip_to_login)
        }

        btnEnable.setOnClickListener { handleEnable() }
    }

    private fun handleEnable() {
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL

        when (BiometricManager.from(requireContext()).canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> showPrompt(authenticators)

            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val enrollIntent = Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                        putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED, authenticators)
                    }
                    enrollLauncher.launch(enrollIntent)
                } else {
                    Toast.makeText(
                        requireContext(),
                        "No biometrics enrolled. Please add Face/Fingerprint in Settings.",
                        Toast.LENGTH_LONG
                    ).show()
                    startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                }
            }

            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                Toast.makeText(requireContext(), "Biometric hardware unavailable on this device.", Toast.LENGTH_LONG).show()
            }

            else -> Toast.makeText(requireContext(), "Biometrics not available.", Toast.LENGTH_LONG).show()
        }
    }

    private fun showPrompt(authenticators: Int) {
        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Enable quick sign-in")
            .setSubtitle("Confirm your identity to enable biometric login")
            .setConfirmationRequired(false)


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(authenticators)
        } else {
            @Suppress("DEPRECATION")
            builder.setDeviceCredentialAllowed(
                (authenticators and BiometricManager.Authenticators.DEVICE_CREDENTIAL) != 0
            )
        }

        val promptInfo = builder.build()

        val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                saveBiometricEnabled(true)
                Toast.makeText(requireContext(), "Biometrics enabled", Toast.LENGTH_SHORT).show()
                safeNavigate(R.id.action_biometric_to_admin)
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
        // debounce taps
        btnEnable.isEnabled = false
        btnEnable.postDelayed({ btnEnable.isEnabled = true }, 500)
        btnSkip.isEnabled = false
        btnSkip.postDelayed({ btnSkip.isEnabled = true }, 500)
    }

    private fun saveBiometricEnabled(enabled: Boolean) {
        // Keep this consistent with LoginFragment.refreshBiometricCard()
        Prefs(requireContext()).biometricEnabled = enabled
    }
}
