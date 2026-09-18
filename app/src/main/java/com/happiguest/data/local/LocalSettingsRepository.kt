package com.happiguest.data.local

import com.happiguest.domain.model.AppSettings
import com.happiguest.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class LocalSettingsRepository : SettingsRepository {
    private val mutex = Mutex()
    private val settings = MutableStateFlow(AppSettings())

    override fun observeSettings(): Flow<AppSettings> = settings.asStateFlow()

    override suspend fun getSettings(): AppSettings = settings.value

    override suspend fun updateVibration(enabled: Boolean) = mutex.withLock {
        settings.value = settings.value.copy(vibrationEnabled = enabled)
    }

    override suspend fun updateSound(enabled: Boolean) = mutex.withLock {
        settings.value = settings.value.copy(soundEnabled = enabled)
    }

    override suspend fun updateAutoReturnToScanner(enabled: Boolean) = mutex.withLock {
        settings.value = settings.value.copy(autoReturnToScanner = enabled)
    }

    override suspend fun updateOnlineState(isOnline: Boolean) = mutex.withLock {
        settings.value = settings.value.copy(isOnlineSimulated = isOnline)
    }

    override suspend fun updateSimulatedDeviceName(name: String) = mutex.withLock {
        settings.value = settings.value.copy(simulatedDeviceName = name.trim())
    }
}
