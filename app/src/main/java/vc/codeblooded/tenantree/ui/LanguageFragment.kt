package vc.codeblooded.tenantree.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.card.MaterialCardView
import com.google.android.material.radiobutton.MaterialRadioButton
import vc.codeblooded.tenantree.R

class LanguageFragment : Fragment() {

    private lateinit var cardEn: MaterialCardView
    private lateinit var cardZu: MaterialCardView
    private lateinit var cardAf: MaterialCardView
    private lateinit var rbEn: MaterialRadioButton
    private lateinit var rbZu: MaterialRadioButton
    private lateinit var rbAf: MaterialRadioButton

    private enum class Lang(val tag: String) {
        EN("en"),
        ZU("zu"),
        AF("af")
    }

    private var selected: Lang = Lang.EN
    private var navigated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Restore last chosen language (default EN)
        selected = prefsToLang(requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LANG, Lang.EN.tag))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_language, container, false)

    override fun onResume() {
        super.onResume()

        val window = requireActivity().window
        window.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
        window.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightNavigationBars = true
        navigated = false
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        cardEn = view.findViewById(R.id.cardEnglish)
        cardZu = view.findViewById(R.id.cardZulu)
        cardAf = view.findViewById(R.id.cardAfr)
        rbEn = view.findViewById(R.id.rbEnglish)
        rbZu = view.findViewById(R.id.rbZulu)
        rbAf = view.findViewById(R.id.rbAfr)


        val selEn: (View) -> Unit = { setSelected(Lang.EN) }
        val selZu: (View) -> Unit = { setSelected(Lang.ZU) }
        val selAf: (View) -> Unit = { setSelected(Lang.AF) }

        listOf(cardEn, rbEn).forEach { it.setOnClickListener(selEn) }
        listOf(cardZu, rbZu).forEach { it.setOnClickListener(selZu) }
        listOf(cardAf, rbAf).forEach { it.setOnClickListener(selAf) }

        // Initial state reflects saved preference
        setSelected(selected)

        view.findViewById<View>(R.id.btnContinue).setOnClickListener {

            requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LANG, selected.tag)
                .apply()


            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(selected.tag)
            )

            // Continue to Login
            safeNavigate(R.id.action_language_to_login)
        }
    }

    private fun setSelected(lang: Lang) {
        selected = lang

        val selectedBg = requireContext().getColor(R.color.brand_mint_200)
        val unselectedBg = requireContext().getColor(R.color.white)

        fun MaterialCardView.applySelection(isSelected: Boolean) {
            setCardBackgroundColor(if (isSelected) selectedBg else unselectedBg)
            strokeWidth = 0
            // subtle elevation on selected to match the pill look
            cardElevation = if (isSelected) 1.5f else 0f
        }

        cardEn.applySelection(lang == Lang.EN)
        cardZu.applySelection(lang == Lang.ZU)
        cardAf.applySelection(lang == Lang.AF)

        rbEn.isChecked = lang == Lang.EN
        rbZu.isChecked = lang == Lang.ZU
        rbAf.isChecked = lang == Lang.AF
    }

    private fun prefsToLang(tag: String?): Lang = when (tag?.lowercase()) {
        Lang.ZU.tag -> Lang.ZU
        Lang.AF.tag -> Lang.AF
        else -> Lang.EN
    }


    private fun safeNavigate(actionId: Int) {
        if (navigated) return
        navigated = true
        runCatching { findNavController().navigate(actionId) }
            .onFailure {
                // Fallback to direct destination if action ID changes
                runCatching { findNavController().navigate(R.id.loginFragment) }
            }
    }

    companion object {
        private const val PREFS = "settings"
        private const val KEY_LANG = "app_lang"
    }
}

