package vc.codeblooded.tenantree.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.text.*
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.UnderlineSpan
import android.view.*
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.children
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import vc.codeblooded.tenantree.R

class VerifyOtpFragment : Fragment() {

    companion object {

        private const val ARG_EMAIL = "email"
        private const val ARG_CODE_LEN = "code_len"
        private const val ARG_ALLOW_BIO = "allow_bio"
        private const val ARG_BIO_CHECKED = "bio_checked"
        private const val ARG_TITLE = "title"
        private const val ARG_SUBTITLE_PREFIX = "subtitle_prefix"

        // Nav-graph keys
        private const val ARG_CODE_LENGTH = "codeLength"
        private const val ARG_OBFUSCATE_EMAIL = "obfuscateEmail"

        private const val STATE_CODE = "otp_state_code"
        private const val STATE_BIO = "otp_state_bio"


        fun newInstance(
            email: String,
            codeLength: Int = 6,
            allowBiometric: Boolean = true,
            biometricChecked: Boolean = false,
            title: String = "Verify your account",
            subtitlePrefix: String = "Enter the %d-digit code sent to"
        ) = VerifyOtpFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_EMAIL, email)
                putInt(ARG_CODE_LEN, codeLength)
                putBoolean(ARG_ALLOW_BIO, allowBiometric)
                putBoolean(ARG_BIO_CHECKED, biometricChecked)
                putString(ARG_TITLE, title)
                putString(ARG_SUBTITLE_PREFIX, subtitlePrefix)
            }
        }
    }

    private lateinit var otpContainer: LinearLayout
    private lateinit var btnVerify: MaterialButton
    private var swBiometric: SwitchMaterial? = null

    private var email: String = ""
    private var codeLen: Int = 6
    private var allowBiometric: Boolean = true
    private var obfuscateEmail: Boolean = true
    private var initialBioChecked: Boolean = false
    private var restoredCode: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restoredCode = savedInstanceState?.getString(STATE_CODE)
        initialBioChecked = savedInstanceState?.getBoolean(STATE_BIO, false) ?: false
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_verify_otp, container, false)

    override fun onResume() {
        super.onResume()
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val args = requireArguments()
        email = args.getString(ARG_EMAIL) ?: args.getString("email").orEmpty()

        codeLen = when {
            args.containsKey(ARG_CODE_LENGTH) -> args.getInt(ARG_CODE_LENGTH)
            args.containsKey(ARG_CODE_LEN)    -> args.getInt(ARG_CODE_LEN)
            else                              -> 6
        }.coerceIn(4, 8)

        allowBiometric = when {
            args.containsKey(ARG_ALLOW_BIO) -> args.getBoolean(ARG_ALLOW_BIO, true)
            else                            -> true
        }

        obfuscateEmail = when {
            args.containsKey(ARG_OBFUSCATE_EMAIL) -> args.getBoolean(ARG_OBFUSCATE_EMAIL, true)
            else                                  -> true
        }

        initialBioChecked = when {
            savedInstanceState != null -> initialBioChecked
            args.containsKey(ARG_BIO_CHECKED) -> args.getBoolean(ARG_BIO_CHECKED, false)
            else -> false
        }

        val title = args.getString(ARG_TITLE) ?: "Verify your account"
        val subtitlePrefix = args.getString(ARG_SUBTITLE_PREFIX) ?: "Enter the %d-digit code sent to"


        otpContainer = view.findViewById(R.id.otpContainer)
        btnVerify    = view.findViewById(R.id.btnVerify)
        swBiometric  = view.findViewById(R.id.swBiometric) as? SwitchMaterial
        val rowBiometric = view.findViewById<View>(R.id.rowBiometric)

        view.findViewById<TextView>(R.id.tvTitle)?.text = title

        val emailForUi = if (obfuscateEmail) maskEmail(email) else email
        view.findViewById<TextView>(R.id.tvSubtitle)?.text = String.format(subtitlePrefix, codeLen)
        view.findViewById<TextView>(R.id.tvEmail)?.text = emailForUi

        if (rowBiometric != null && swBiometric != null) {
            rowBiometric.visibility = if (allowBiometric) View.VISIBLE else View.GONE
            swBiometric?.isChecked = initialBioChecked
        }

        // Build cells and restore/paste
        buildOtpCells()

        restoredCode?.takeIf { it.length == codeLen }?.let { fillCode(it) }
            ?: run { tryAutofillFromClipboard() }

        // Links “Resend code • Change email”
        setHelpLinks(view)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_CODE, getOtpCode())
        outState.putBoolean(STATE_BIO, swBiometric?.isChecked == true)
        super.onSaveInstanceState(outState)
    }

    // ---------------------------------------------------------------------------------------------
    // UI helpers
    // ---------------------------------------------------------------------------------------------

    private fun buildOtpCells() {
        otpContainer.removeAllViews()

        val lp = LinearLayout.LayoutParams(dp(44), dp(56)).apply {
            val m = dp(6)
            setMargins(m, 0, m, 0)
        }

        repeat(codeLen) { index ->
            val et = EditText(requireContext()).apply {
                layoutParams = lp
                background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_otp_cell)
                setTextColor(ContextCompat.getColor(requireContext(), R.color.neutral_700))
                textSize = 18f
                gravity = Gravity.CENTER
                isSingleLine = true

                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_NORMAL
                filters = arrayOf(InputFilter.LengthFilter(1))
                imeOptions = if (index == codeLen - 1) EditorInfo.IME_ACTION_DONE else EditorInfo.IME_ACTION_NEXT
                setPadding(0, 0, 0, 0)
                contentDescription = "OTP digit ${index + 1}"
            }

            et.addTextChangedListener(object : TextWatcher {
                private var previous = ""
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                    previous = s?.toString().orEmpty()
                }
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

                    val str = s?.toString() ?: ""
                    if (str.length > 1) {
                        distributePaste(index, str)
                    } else if (str.length == 1 && previous.isEmpty()) {

                        (otpContainer.getChildAt(index + 1) as? EditText)?.requestFocus()
                    }
                    updateVerifyEnabled()
                }
                override fun afterTextChanged(s: Editable?) {}
            })

            et.setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    onVerifyClick()
                    true
                } else false
            }

            et.setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN &&
                    keyCode == KeyEvent.KEYCODE_DEL &&
                    et.text.isNullOrEmpty()
                ) {
                    (otpContainer.getChildAt(index - 1) as? EditText)?.apply {
                        requestFocus()
                        setSelection(text?.length ?: 0)
                    }
                }
                false
            }

            otpContainer.addView(et)
        }


        (otpContainer.getChildAt(0) as? EditText)?.requestFocus()

        btnVerify.setOnClickListener { onVerifyClick() }
        updateVerifyEnabled()
    }

    private fun onVerifyClick() {
        val code = getOtpCode()
        if (code.length != codeLen || !code.all { it.isDigit() }) {

            view?.performHapticFeedback(HapticFeedbackConstants.REJECT)
            Toast.makeText(requireContext(), "Enter the $codeLen-digit code", Toast.LENGTH_SHORT).show()
            return
        }


        Toast.makeText(requireContext(), "Verified!", Toast.LENGTH_SHORT).show()
        nextAfterSuccess()
    }

    private fun nextAfterSuccess() {
        val wantsBiometric = swBiometric?.isChecked == true
        if (wantsBiometric) {
            safeNavigate(R.id.action_otp_to_biometric_setup)
        } else {
            safeNavigate(R.id.action_otp_to_admin)
        }
    }

    private fun safeNavigate(actionId: Int) {
        runCatching { findNavController().navigate(actionId) }
        btnVerify.isEnabled = false
        btnVerify.postDelayed({ btnVerify.isEnabled = true }, 500)
    }

    private fun updateVerifyEnabled() {
        btnVerify.isEnabled = getOtpCode().length == codeLen
    }

    private fun getOtpCode(): String =
        otpContainer.children.joinToString("") { (it as EditText).text?.toString().orEmpty() }

    private fun distributePaste(startIndex: Int, pasted: String) {
        val digits = pasted.filter { it.isDigit() }.take(codeLen)
        for (i in digits.indices) {
            val idx = startIndex + i
            val et = otpContainer.getChildAt(idx) as? EditText ?: break
            et.setText(digits[i].toString())
        }

        val nextEmpty = (0 until codeLen).firstOrNull {
            (otpContainer.getChildAt(it) as? EditText)?.text.isNullOrEmpty()
        }
        if (nextEmpty != null) {
            (otpContainer.getChildAt(nextEmpty) as? EditText)?.requestFocus()
        } else {
            otpContainer.clearFocus()
        }
    }

    private fun tryAutofillFromClipboard() {
        val cm = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip: ClipData = cm.primaryClip ?: return
        val text = clip.getItemAt(0)?.coerceToText(requireContext())?.toString()?.trim().orEmpty()
        val digits = text.filter { it.isDigit() }
        if (digits.length == codeLen) {
            fillCode(digits)
        }
    }

    private fun fillCode(code: String) {
        val take = code.take(codeLen)
        take.forEachIndexed { i, ch ->
            (otpContainer.getChildAt(i) as? EditText)?.setText(ch.toString())
        }
        updateVerifyEnabled()
    }

    private fun maskEmail(email: String): String {
        val at = email.indexOf('@')
        if (at <= 1) return email
        val name = email.substring(0, at)
        val domain = email.substring(at)
        val keepStart = name.take(2)
        val keepEnd = name.takeLast(1)
        val masked = "*".repeat((name.length - keepStart.length - keepEnd.length).coerceAtLeast(1))
        return "$keepStart$masked$keepEnd$domain"
    }

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()


    private fun setHelpLinks(root: View) {
        val tv = root.findViewById<TextView>(R.id.tvHelp) ?: return
        val base = "Didn't get the code?  Resend code • Change email"
        val ss = SpannableString(base)

        val mint = ContextCompat.getColor(requireContext(), R.color.info_500)

        fun style(start: Int, end: Int, onClick: () -> Unit) {
            ss.setSpan(object : ClickableSpan() {
                override fun onClick(widget: View) = onClick()
                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.isUnderlineText = true
                    ds.color = mint
                }
            }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            ss.setSpan(ForegroundColorSpan(mint), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            ss.setSpan(UnderlineSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val resendStart = base.indexOf("Resend code")
        val resendEnd = resendStart + "Resend code".length
        val changeStart = base.indexOf("Change email")
        val changeEnd = changeStart + "Change email".length

        if (resendStart >= 0 && changeStart >= 0) {
            style(resendStart, resendEnd) { onResendCode() }
            style(changeStart, changeEnd) { onChangeEmail() }
        }

        tv.text = ss
        tv.movementMethod = LinkMovementMethod.getInstance()
        tv.highlightColor = ContextCompat.getColor(requireContext(), android.R.color.transparent)
    }

    private fun onResendCode() {

        Toast.makeText(requireContext(), "Resent code to $email", Toast.LENGTH_SHORT).show()
    }

    private fun onChangeEmail() {

        runCatching { findNavController().popBackStack() }
        Toast.makeText(requireContext(), "Change email", Toast.LENGTH_SHORT).show()
    }
}
