package vc.codeblooded.tenantree.ui

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.AuthError
import vc.codeblooded.tenantree.data.AuthRepository
import vc.codeblooded.tenantree.data.AuthResult
import vc.codeblooded.tenantree.data.remote.LoginResponse
import vc.codeblooded.tenantree.util.BiometricUtil
import vc.codeblooded.tenantree.util.Prefs
import vc.codeblooded.tenantree.util.TokenStore
import vc.codeblooded.tenantree.util.RoleNavigator

class LoginFragment : Fragment() {

    private val googleLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account.idToken
                if (idToken.isNullOrBlank()) {
                    toast("Google sign-in returned no token")
                    return@registerForActivityResult
                }

                setBusy(true, getString(R.string.signing_in))
                viewLifecycleOwner.lifecycleScope.launch {
                    when (val res = repo.loginWithGoogle(idToken)) {
                        is AuthResult.Success -> navigateAfterLogin(res.data.roles)
                        is AuthResult.Error -> toast(errorText(res.error))
                    }
                    setBusy(false)
                }
            } catch (ex: ApiException) {
                toast(getString(R.string.google_sign_in_failed, ex.statusCode))
            }
        }


    private lateinit var toggle: MaterialButtonToggleGroup
    private lateinit var btnLoginTab: MaterialButton
    private lateinit var btnRegisterTab: MaterialButton
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var cbRemember: CheckBox
    private lateinit var btnLogin: MaterialButton
    private lateinit var btnGoogle: MaterialButton
    private lateinit var cardBiometric: View
    private lateinit var tvForgot: View

    private lateinit var googleClient: GoogleSignInClient

    private lateinit var repo: AuthRepository
    private lateinit var prefs: Prefs
    private lateinit var tokenStore: TokenStore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_login, container, false)

    override fun onResume() {
        super.onResume()
        val window = requireActivity().window
        window.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
        window.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        toggle         = view.findViewById(R.id.toggleAuth)
        btnLoginTab    = view.findViewById(R.id.btnLoginTab)
        btnRegisterTab = view.findViewById(R.id.btnRegisterTab)
        etEmail        = view.findViewById(R.id.etEmail)
        etPassword     = view.findViewById(R.id.etPassword)
        cbRemember     = view.findViewById(R.id.cbRemember)
        btnLogin       = view.findViewById(R.id.btnLogin)
        btnGoogle      = view.findViewById(R.id.btnGoogle)
        cardBiometric  = view.findViewById(R.id.cardBiometric)
        tvForgot       = view.findViewById(R.id.tvForgot)

        repo       = AuthRepository.get(requireContext())
        prefs      = Prefs(requireContext())
        tokenStore = TokenStore(requireContext())

        btnLoginTab.isChecked = true
        toggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked && checkedId == R.id.btnRegisterTab) {
                safeNavigate(R.id.action_login_to_register)
                toggle.check(R.id.btnLoginTab)
            }
        }

        tvForgot.setOnClickListener { safeNavigate(R.id.action_login_to_forgot) }

        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { onLoginClick(); true } else false
        }

        btnLogin.setOnClickListener { onLoginClick() }
        btnGoogle.setOnClickListener { onGoogleClick() }

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.google_web_client_id))
            .requestEmail()
            .build()
        googleClient = GoogleSignIn.getClient(requireContext(), gso)

        refreshBiometricCard()
        cardBiometric.setOnClickListener { onBiometricClick() }
    }

    private fun onLoginClick() {
        val email = etEmail.text?.toString()?.trim().orEmpty()
        val pass  = etPassword.text?.toString().orEmpty()

        when {
            email.isBlank() -> { toast("Email is required"); return }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> { toast("Enter a valid email"); return }
            pass.length < 8 -> { toast("Password must be at least 8 characters"); return }
        }

        setBusy(true, getString(R.string.signing_in))

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                when (val result: AuthResult<LoginResponse> = repo.login(email, pass)) {
                    is AuthResult.Success -> {
                        prefs.rememberMe = cbRemember.isChecked
                        navigateAfterLogin(result.data.roles)
                    }
                    is AuthResult.Error -> toast(errorText(result.error))
                }
            } catch (_: CancellationException) {
            } catch (he: HttpException) {
                toast(he.message())
            } catch (_: Exception) {
                toast("Could not sign in. Check your connection and try again.")
            } finally {
                setBusy(false)
                refreshBiometricCard()
            }
        }
    }

    private fun onBiometricClick() {
        val hasToken = !tokenStore.getToken().isNullOrBlank()
        val (ok, reason) = BiometricUtil.canAuthenticate(requireContext())
        when {
            !ok -> toast(reason)
            !hasToken -> toast("Please sign in once before using biometrics.")
            else -> BiometricUtil.authenticate(
                fragment = this,
                title = "Biometric verification",
                subtitle = "Use Face/Touch ID to sign in",
                onSuccess = {
                    val roles = tokenStore.getRolesCsv()
                        ?.split(",")
                        ?.map { it.trim() }
                    navigateAfterLogin(roles ?: emptyList())
                },
                onError = { toast(it) }
            )
        }
    }

    private fun navigateAfterLogin(roles: List<String>) {
        val nav = findNavController()
        val opts = navOptions { popUpTo(R.id.loginFragment) { inclusive = true } }

        when (RoleNavigator.decide(roles)) {
            RoleNavigator.Destination.ADMIN -> {
                runCatching { nav.navigate(R.id.adminDashboardFragment, null, opts) }
                    .onFailure { runCatching { nav.navigate(R.id.action_login_to_admin) } }
            }
            RoleNavigator.Destination.MANAGER ->
                runCatching { nav.navigate(R.id.managerHostFragment, null, opts) }
            RoleNavigator.Destination.CARETAKER ->
                runCatching { nav.navigate(R.id.caretakerHostFragment, null, opts) }
            RoleNavigator.Destination.TENANT ->
                runCatching { nav.navigate(R.id.tenantHostFragment, null, opts) }
            RoleNavigator.Destination.PROSPECT ->
                runCatching { nav.navigate(R.id.prospectHostFragment, null, opts) }
            RoleNavigator.Destination.SIGN_IN ->
                runCatching { nav.navigate(R.id.prospectHostFragment, null, opts) }
        }
    }

    private fun refreshBiometricCard() {
        val (ok, _) = BiometricUtil.canAuthenticate(requireContext())
        val show = ok && !tokenStore.getToken().isNullOrBlank() && prefs.biometricEnabled
        cardBiometric.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun onGoogleClick() {
        googleLauncher.launch(googleClient.signInIntent)
    }

    private fun safeNavigate(actionId: Int) {
        runCatching { findNavController().navigate(actionId) }
        btnLogin.isEnabled = false
        btnLogin.postDelayed({ btnLogin.isEnabled = true }, 500)
        btnRegisterTab.isEnabled = false
        btnRegisterTab.postDelayed({ btnRegisterTab.isEnabled = true }, 500)
    }

    private fun setBusy(busy: Boolean, text: String? = null) {
        btnLogin.isEnabled = !busy
        etEmail.isEnabled = !busy
        etPassword.isEnabled = !busy
        cbRemember.isEnabled = !busy
        if (busy) {
            btnLogin.tag = btnLogin.text
            btnLogin.text = text ?: getString(R.string.loading)
        } else {
            (btnLogin.tag as? CharSequence)?.let { btnLogin.text = it }
        }
    }

    private fun errorText(e: AuthError): String = when (e) {
        is AuthError.Network      -> e.message ?: "Network error"
        is AuthError.Unauthorized -> e.message ?: "Unauthorized"
        is AuthError.Validation   -> e.message ?: "Invalid input"
        is AuthError.Server       -> e.message ?: "Server error"
        is AuthError.Unknown      -> e.message ?: "Unknown error"
    }

    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
}
