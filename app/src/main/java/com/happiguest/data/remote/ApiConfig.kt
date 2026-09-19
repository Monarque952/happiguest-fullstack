package com.happiguest.data.remote

import com.happiguest.BuildConfig

object ApiConfig {
    val baseUrl: String
        get() {
            return validateBaseUrl(BuildConfig.HAPPIGUEST_API_BASE_URL, BuildConfig.DEBUG)
        }

    internal fun validateBaseUrl(value: String, isDebug: Boolean): String {
        val configured = value.trim()
        if (configured.isEmpty()) {
            if (isDebug) return "http://127.0.0.1:8080/"
            error("HAPPIGUEST_API_BASE_URL must be configured for release builds")
        }
        require(isDebug || configured.startsWith("https://", ignoreCase = true)) {
            "Release builds require an HTTPS HAPPIGUEST_API_BASE_URL"
        }
        return configured.ensureTrailingSlash()
    }

    private fun String.ensureTrailingSlash(): String = if (endsWith('/')) this else "$this/"
}
