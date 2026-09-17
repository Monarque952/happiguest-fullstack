package com.happiguest.domain.model

data class AppSettings(
    val vibrationEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val autoReturnToScanner: Boolean = true,
    val isOnlineSimulated: Boolean = true,
    val simulatedDeviceName: String = "Terminal Entrée Principale (Pixel 8)",
    val appVersion: String = "v1.0.0 (HappiGuest Native)",
    val eventName: String = "Landry & Winnie (25 Septembre 2026)"
)
