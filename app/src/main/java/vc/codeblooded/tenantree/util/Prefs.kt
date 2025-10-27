package vc.codeblooded.tenantree.util

import android.content.Context
import androidx.core.content.edit

class Prefs(context: Context) {
    private val p = context.getSharedPreferences("tenantree_prefs", Context.MODE_PRIVATE)

    var rememberMe: Boolean
        get() = p.getBoolean("remember_me", false)
        set(v) = p.edit { putBoolean("remember_me", v) }

    var biometricEnabled: Boolean
        get() = p.getBoolean("biometric_enabled", false)
        set(v) = p.edit { putBoolean("biometric_enabled", v) }

    var enableBiometricAfterNextLogin: Boolean
        get() = p.getBoolean("enable_bio_next", false)
        set(v) = p.edit { putBoolean("enable_bio_next", v) }
}

