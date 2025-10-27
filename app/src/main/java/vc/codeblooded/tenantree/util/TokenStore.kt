package vc.codeblooded.tenantree.util

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class TokenStore(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun save(token: String, expiresAtUtc: String, rolesCsv: String) {
        prefs.edit()
            .putString("jwt", token)
            .putString("exp", expiresAtUtc)
            .putString("roles", rolesCsv)
            .apply()
    }

    fun getToken(): String? = prefs.getString("jwt", null)
    fun getExpiresAtUtc(): String? = prefs.getString("exp", null)
    fun getRolesCsv(): String? = prefs.getString("roles", null)

    fun clear() = prefs.edit().clear().apply()
}
