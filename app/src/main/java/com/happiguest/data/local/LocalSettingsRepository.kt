package com.happiguest.data.local

import android.content.Context
import com.happiguest.domain.model.AppSettings
import com.happiguest.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class LocalSettingsRepository(context: Context) : SettingsRepository {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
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

    override suspend fun getSelectedEventId(): String? = mutex.withLock {
        preferences.getString(SELECTED_EVENT_ID_KEY, null)
    }

    override suspend fun setSelectedEventId(eventId: String?) = mutex.withLock {
        preferences.edit().apply {
            if (eventId == null) remove(SELECTED_EVENT_ID_KEY) else putString(SELECTED_EVENT_ID_KEY, eventId)
        }.apply()
    }

    private companion object {
        const val PREFERENCES_NAME = "happiguest_settings"
        const val SELECTED_EVENT_ID_KEY = "selected_event_id"
    }
}
