package vc.codeblooded.tenantree.ui

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.core.content.getSystemService
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.google.android.material.button.MaterialButton
import vc.codeblooded.tenantree.R

class ForgotPasswordFragment : Fragment() {

    private lateinit var etEmail: EditText
    private lateinit var btnSend: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_forgot, container, false)

    override fun onResume() {
        super.onResume()
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        etEmail = view.findViewById(R.id.etEmail)
        btnSend = view.findViewById(R.id.btnSend)


        arguments?.getString("email")?.let { if (it.isNotBlank()) etEmail.setText(it) }

        btnSend.setOnClickListener { onSendClick() }
    }

    private fun onSendClick() {
        val email = etEmail.text?.toString()?.trim().orEmpty()

        when {
            email.isBlank() -> { toast("Email is required"); return }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> { toast("Enter a valid email"); return }
        }

        setLoading(true)
        hideKeyboard()


        etEmail.postDelayed({
            setLoading(false)
            toast("If an account exists for $email, a reset link has been sent.")
            safeNavigateToLogin()
        }, 600)
    }

    private fun setLoading(isLoading: Boolean) {
        btnSend.isEnabled = !isLoading
        btnSend.text = if (isLoading) getString(R.string.loading) else getString(R.string.send_reset_link)
    }

    private fun hideKeyboard() {
        requireContext().getSystemService<InputMethodManager>()
            ?.hideSoftInputFromWindow(view?.windowToken, 0)
    }

    private fun safeNavigateToLogin() {
        val nav = findNavController()
        val opts = navOptions { popUpTo(R.id.forgotPasswordFragment) { inclusive = true } }
        runCatching { nav.navigate(R.id.loginFragment, null, opts) }
    }

    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
}
