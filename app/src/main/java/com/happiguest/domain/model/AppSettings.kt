package com.happiguest.domain.model

import com.happiguest.BuildConfig

data class AppSettings(
    val vibrationEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val autoReturnToScanner: Boolean = true,
    val appVersion: String = "v${BuildConfig.VERSION_NAME} (HappiGuest Native)",
    val eventName: String = "Aucun événement sélectionné"
)
