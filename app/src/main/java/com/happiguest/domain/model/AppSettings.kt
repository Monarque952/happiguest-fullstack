package com.happiguest.domain.model

data class AppSettings(
    val vibrationEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val autoReturnToScanner: Boolean = true,
    val appVersion: String = "v1.0.0 (HappiGuest Native)",
    val eventName: String = "Landry & Winnie (25 Septembre 2026)"
)
