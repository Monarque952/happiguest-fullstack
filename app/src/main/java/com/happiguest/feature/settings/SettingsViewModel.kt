package com.happiguest.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.happiguest.domain.model.AppSettings
import com.happiguest.domain.model.ConnectionState
import com.happiguest.domain.repository.AuthRepository
import com.happiguest.domain.repository.SettingsRepository
import com.happiguest.domain.repository.EventContextRepository
import com.happiguest.domain.model.EventMembership
import com.happiguest.domain.model.MembershipStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import com.happiguest.domain.model.User
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.Flow

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val currentUser: User? = null,
    val connectionState: ConnectionState = ConnectionState.SERVER_UNAVAILABLE,
    val isLoading: Boolean = false,
    val isResetting: Boolean = false,
    val message: String? = null,
    val eventMemberships: List<EventMembership> = emptyList(),
    val selectedEventId: String? = null,
    val eventLoading: Boolean = false,
    val eventError: String? = null,
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val connectionState: Flow<ConnectionState>,
    private val eventContextRepository: EventContextRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
        observeEventContext()
        refreshEvents()
    }

    private fun observeEventContext() {
        viewModelScope.launch {
            combine(
                eventContextRepository.observeMemberships(),
                eventContextRepository.observeSelectedEventId(),
            ) { memberships, selectedId -> memberships to selectedId }
                .collect { (memberships, selectedId) ->
                    _uiState.update { it.copy(eventMemberships = memberships, selectedEventId = selectedId) }
                }
        }
    }

    fun refreshEvents() {
        viewModelScope.launch {
            _uiState.update { it.copy(eventLoading = true, eventError = null) }
            eventContextRepository.refresh()
                .onFailure { error ->
                    _uiState.update {
                        it.copy(eventLoading = false, eventError = error.message ?: "Impossible de charger vos événements.")
                    }
                }
                .onSuccess {
                    _uiState.update { it.copy(eventLoading = false, eventError = null) }
                }
        }
    }

    fun selectEvent(eventId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(eventLoading = true, eventError = null, message = null) }
            eventContextRepository.selectEvent(eventId)
                .onFailure { error ->
                    _uiState.update {
                        it.copy(eventLoading = false, eventError = error.message ?: "Impossible de sélectionner cet événement.")
                    }
                }
                .onSuccess {
                    _uiState.update { it.copy(eventLoading = false, message = "Événement actif mis à jour.") }
                }
        }
    }

    val activeMemberships: List<EventMembership>
        get() = _uiState.value.eventMemberships.filter {
            it.status == MembershipStatus.ACTIVE && it.eventStatus == com.happiguest.domain.model.EventStatus.ACTIVE && it.operational
        }

    private fun loadSettings() {
        viewModelScope.launch {
            combine(
                settingsRepository.observeSettings(),
                authRepository.observeCurrentUser(),
                connectionState
            ) { settings, user, network ->
                Triple(settings, user, network)
            }.collect { (settings, user, network) ->
                _uiState.update { it.copy(settings = settings, currentUser = user, connectionState = network) }
            }
        }
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateVibration(enabled)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSound(enabled)
        }
    }

    fun setAutoReturnToScanner(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateAutoReturnToScanner(enabled)
        }
    }

    companion object {
        fun provideFactory(
            settingsRepository: SettingsRepository,
            authRepository: AuthRepository,
            connectionState: Flow<ConnectionState>
            , eventContextRepository: EventContextRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(
                    settingsRepository,
                    authRepository,
                    connectionState,
                    eventContextRepository,
                ) as T
            }
        }
    }
}
