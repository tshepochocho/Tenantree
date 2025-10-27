package vc.codeblooded.tenantree.util

import android.content.Context
import vc.codeblooded.tenantree.BuildConfig
import vc.codeblooded.tenantree.R

object BaseUrlProvider {
    fun get(context: Context): String {
        val s = runCatching { context.getString(R.string.api_base_url) }.getOrNull()
        val base = when {
            !s.isNullOrBlank() -> s
            BuildConfig.API_BASE_URL.isNotBlank() -> BuildConfig.API_BASE_URL
            else -> "http://10.0.2.2:7249/"
        }
        return if (base.endsWith("/")) base else "$base/"
    }
}
