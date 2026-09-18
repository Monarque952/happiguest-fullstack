package com.happiguest.data.remote

import com.happiguest.BuildConfig

object ApiConfig {
    val baseUrl: String
        get() {
            val configured = BuildConfig.HAPPIGUEST_API_BASE_URL.trim()
            if (configured.isNotEmpty()) return configured.ensureTrailingSlash()
            if (BuildConfig.DEBUG) return "http://127.0.0.1:8080/"
            error("HAPPIGUEST_API_BASE_URL must be configured for release builds")
        }

    private fun String.ensureTrailingSlash(): String = if (endsWith('/')) this else "$this/"
}

