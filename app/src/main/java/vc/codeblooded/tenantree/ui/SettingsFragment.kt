package vc.codeblooded.tenantree.ui

import android.content.Context
import android.os.Bundle
import android.view.*
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.radiobutton.MaterialRadioButton
import kotlinx.coroutines.launch
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.AuthRepository
import vc.codeblooded.tenantree.data.AuthResult
import vc.codeblooded.tenantree.data.remote.MeResponse
import vc.codeblooded.tenantree.util.TokenStore
import androidx.security.crypto.EncryptedSharedPreferences
import android.content.SharedPreferences
import androidx.security.crypto.MasterKey

class SettingsFragment : Fragment() {

    private lateinit var repo: AuthRepository
    private lateinit var tokenStore: TokenStore

    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var btnChangeAvatar: MaterialButton

    private lateinit var cardLanguage: MaterialCardView
    private lateinit var tvLanguageValue: TextView

    private lateinit var rbThemeLight: MaterialRadioButton
    private lateinit var rbThemeDark: MaterialRadioButton

    private lateinit var swPush: Switch
    private lateinit var swBiometric: Switch
    private lateinit var btnChangePassword: MaterialButton
    private lateinit var tvVersion: TextView
    private lateinit var btnSignOut: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_settings, container, false)

    override fun onResume() {
        super.onResume()
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        repo = AuthRepository.get(requireContext())
        tokenStore = TokenStore(requireContext())

        // Header card
        tvName = view.findViewById(R.id.tvName)
        tvEmail = view.findViewById(R.id.tvEmail)
        btnChangeAvatar = view.findViewById(R.id.btnChangeAvatar)

        // Preferences
        cardLanguage = view.findViewById(R.id.cardLanguage)
        tvLanguageValue = view.findViewById(R.id.tvLanguageValue)
        rbThemeLight = view.findViewById(R.id.rbThemeLight)
        rbThemeDark = view.findViewById(R.id.rbThemeDark)
        swPush = view.findViewById(R.id.swPush)

        // Security
        swBiometric = view.findViewById(R.id.swBiometric)
        btnChangePassword = view.findViewById(R.id.btnChangePassword)
        tvVersion = view.findViewById(R.id.tvVersion)

        btnSignOut = view.findViewById(R.id.btnSignOut)

        // Load profile
        loadMe()

        // Language (inline picker to avoid leaving Settings)
        tvLanguageValue.text = currentLanguageLabel()
        cardLanguage.setOnClickListener { showLanguagePicker() }

        // Theme
        val theme = prefs().getString(KEY_THEME, THEME_LIGHT) ?: THEME_LIGHT
        rbThemeLight.isChecked = theme == THEME_LIGHT
        rbThemeDark.isChecked = theme == THEME_DARK

        rbThemeLight.setOnClickListener { applyTheme(THEME_LIGHT) }
        rbThemeDark.setOnClickListener { applyTheme(THEME_DARK) }

        // Push toggle (local preference; wire to FCM later)
        swPush.isChecked = prefs().getBoolean(KEY_PUSH, true)
        swPush.setOnCheckedChangeListener { _, isChecked ->
            prefs().edit().putBoolean(KEY_PUSH, isChecked).apply()
            Toast.makeText(requireContext(), if (isChecked) "Push enabled" else "Push disabled", Toast.LENGTH_SHORT).show()
        }

        // Biometric toggle (same encrypted vault used elsewhere)
        swBiometric.isChecked = securePrefs().getBoolean(KEY_BIOMETRIC, false)
        swBiometric.setOnCheckedChangeListener { _, isChecked ->
            securePrefs().edit().putBoolean(KEY_BIOMETRIC, isChecked).apply()
            Toast.makeText(requireContext(), if (isChecked) "Biometric on" else "Biometric off", Toast.LENGTH_SHORT).show()
        }

        btnChangePassword.setOnClickListener {
            // Reuse your ForgotPassword screen flow
            runCatching { findNavController().navigate(R.id.action_global_to_login) }
                .onFailure { Toast.makeText(requireContext(), "Open Forgot Password from Login", Toast.LENGTH_SHORT).show() }
        }

        tvVersion.text = getString(R.string.app_name) + " v" + requireContext().packageManager
            .getPackageInfo(requireContext().packageName, 0).versionName

        btnChangeAvatar.setOnClickListener { Toast.makeText(requireContext(), "Change picture coming soon", Toast.LENGTH_SHORT).show() }

        btnSignOut.setOnClickListener {
            tokenStore.clear()
            Toast.makeText(requireContext(), "Signed out", Toast.LENGTH_SHORT).show()
            runCatching { findNavController().navigate(R.id.action_global_to_login) }
        }
    }

    private fun loadMe() {
        viewLifecycleOwner.lifecycleScope.launch {
            when (val r = repo.me()) {
                is AuthResult.Success -> bindMe(r.data)
                is AuthResult.Error -> {
                    // Not fatal for settings; just show token email if any
                    tvName.text = "User"
                    tvEmail.text = tokenStore.getToken()?.let { "Signed in" } ?: "Not signed in"
                }
            }
        }
    }

    private fun bindMe(me: MeResponse) {
        val full = listOfNotNull(me.firstName, me.lastName).joinToString(" ").ifBlank { me.email }
        tvName.text = full
        tvEmail.text = me.email
    }

    // ---------------- Language ----------------

    private fun showLanguagePicker() {
        val dialog = LanguageChooserDialog { tag ->
            prefs().edit().putString(KEY_LANG, tag).apply()
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
            tvLanguageValue.text = currentLanguageLabel()
        }
        dialog.show(parentFragmentManager, "lang_dialog")
    }

    private fun currentLanguageLabel(): String = when ((prefs().getString(KEY_LANG, "en") ?: "en").lowercase()) {
        "zu" -> "Zulu"
        "af" -> "Afrikaans"
        else -> "English"
    }

    // ---------------- Theme ----------------

    private fun applyTheme(theme: String) {
        prefs().edit().putString(KEY_THEME, theme).apply()
        when (theme) {
            THEME_DARK  -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            THEME_LIGHT -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }

    // ---------------- Pref helpers ----------------

    private fun prefs() =
        requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun securePrefs(): SharedPreferences {
        val mk = MasterKey.Builder(requireContext()).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        return EncryptedSharedPreferences.create(
            requireContext(),
            "secure_prefs",
            mk,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    companion object {
        private const val PREFS = "settings"
        private const val KEY_LANG = "app_lang"
        private const val KEY_THEME = "app_theme"
        private const val KEY_PUSH = "push_enabled"
        private const val KEY_BIOMETRIC = "biometric_enabled"

        private const val THEME_LIGHT = "light"
        private const val THEME_DARK = "dark"
    }
}

/* ----------------- Small inline language dialog ----------------- */
class LanguageChooserDialog(
    private val onPick: (String) -> Unit
) : androidx.fragment.app.DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?) =
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Language")
            .setItems(arrayOf("English", "Zulu", "Afrikaans")) { _, which ->
                val tag = when (which) {
                    1 -> "zu"
                    2 -> "af"
                    else -> "en"
                }
                onPick(tag)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .create()
}
