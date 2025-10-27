package vc.codeblooded.tenantree.ui

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.AuthError
import vc.codeblooded.tenantree.data.AuthRepository
import vc.codeblooded.tenantree.data.AuthResult
import vc.codeblooded.tenantree.data.remote.RegisterResponse

class RegisterFragment : Fragment() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnSignUp: MaterialButton

    private lateinit var repo: AuthRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_register, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        repo = AuthRepository.get(requireContext())

        etName = view.findViewById(R.id.etName)
        etEmail = view.findViewById(R.id.etEmail)
        etPhone = view.findViewById(R.id.etPhone)
        etPassword = view.findViewById(R.id.etPassword)
        btnSignUp = view.findViewById(R.id.btnSignUp)

        btnSignUp.setOnClickListener { onRegisterClick() }
        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { onRegisterClick(); true } else false
        }

        view.findViewById<View>(R.id.tvSignIn)?.setOnClickListener {
            val opts = navOptions { popUpTo(R.id.registerFragment) { inclusive = true } }
            runCatching { findNavController().navigate(R.id.loginFragment, null, opts) }
        }
    }

    private fun onRegisterClick() {
        val fullName = etName.text?.toString()?.trim().orEmpty()
        val first = fullName.substringBefore(' ').ifBlank { fullName }
        val last = fullName.substringAfter(' ', missingDelimiterValue = "")
        val email = etEmail.text?.toString()?.trim().orEmpty()
        val pass  = etPassword.text?.toString().orEmpty()

        when {
            fullName.isBlank() -> { toast("Please enter your full name"); return }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> { toast("Enter a valid email"); return }
            pass.length < 8 -> { toast("Password must be at least 8 characters"); return }
        }

        setBusy(true, getString(R.string.creating_account))

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                when (val result: AuthResult<RegisterResponse> =
                    repo.register(email, pass, first, last)) {
                    is AuthResult.Success -> {
                        toast("Account created")
                        val opts = navOptions { popUpTo(R.id.registerFragment) { inclusive = true } }
                        runCatching { findNavController().navigate(R.id.loginFragment, null, opts) }
                    }
                    is AuthResult.Error -> toast(errorText(result.error))
                }
            } catch (_: CancellationException) {
            } catch (he: HttpException) {
                toast(he.message())
            } catch (_: Exception) {
                toast("Could not create account. Check your connection and try again.")
            } finally {
                setBusy(false)
            }
        }
    }

    private fun setBusy(busy: Boolean, text: String? = null) {
        btnSignUp.isEnabled = !busy
        etName.isEnabled = !busy
        etEmail.isEnabled = !busy
        etPhone.isEnabled = !busy
        etPassword.isEnabled = !busy
        if (busy) {
            btnSignUp.tag = btnSignUp.text
            btnSignUp.text = text ?: getString(R.string.loading)
        } else {
            (btnSignUp.tag as? CharSequence)?.let { btnSignUp.text = it }
        }
    }

    private fun errorText(e: AuthError) = when (e) {
        is AuthError.Network      -> e.message ?: "Network error"
        is AuthError.Unauthorized -> e.message ?: "Unauthorized"
        is AuthError.Validation   -> e.message ?: "Invalid input"
        is AuthError.Server       -> e.message ?: "Server error"
        is AuthError.Unknown      -> e.message ?: "Unknown error"
    }

    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
}

