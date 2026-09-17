package com.happiguest.domain.repository

import com.happiguest.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun getSettings(): AppSettings
    suspend fun updateVibration(enabled: Boolean)
    suspend fun updateSound(enabled: Boolean)
    suspend fun updateAutoReturnToScanner(enabled: Boolean)
    suspend fun updateOnlineState(isOnline: Boolean)
    suspend fun updateSimulatedDeviceName(name: String)
}
