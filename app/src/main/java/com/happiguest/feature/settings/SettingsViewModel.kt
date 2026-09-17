package com.happiguest.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.happiguest.domain.model.AppSettings
import com.happiguest.domain.repository.AuditRepository
import com.happiguest.domain.repository.AuthRepository
import com.happiguest.domain.repository.CheckInRepository
import com.happiguest.domain.repository.InvitationRepository
import com.happiguest.domain.repository.SettingsRepository
import com.happiguest.domain.repository.TableRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import com.happiguest.domain.model.User
import kotlinx.coroutines.flow.combine

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val currentUser: User? = null,
    val isLoading: Boolean = false,
    val isResetting: Boolean = false,
    val message: String? = null
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val invitationRepository: InvitationRepository,
    private val checkInRepository: CheckInRepository,
    private val tableRepository: TableRepository,
    private val auditRepository: AuditRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            combine(
                settingsRepository.observeSettings(),
                authRepository.observeCurrentUser()
            ) { settings, user ->
                settings to user
            }.collect { (settings, user) ->
                _uiState.update { it.copy(settings = settings, currentUser = user) }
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

    fun setOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateOnlineState(!enabled)
        }
    }

    fun resetDemoData(onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isResetting = true) }
            // Re-initialize fake demo repositories
            invitationRepository.resetDemoData()
            checkInRepository.resetDemoData()
            tableRepository.resetDemoData()
            auditRepository.resetDemoData()
            _uiState.update { it.copy(isResetting = false, message = "Données démo réinitialisées avec succès") }
            onComplete()
        }
    }

    companion object {
        fun provideFactory(
            settingsRepository: SettingsRepository,
            invitationRepository: InvitationRepository,
            checkInRepository: CheckInRepository,
            tableRepository: TableRepository,
            auditRepository: AuditRepository,
            authRepository: AuthRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(
                    settingsRepository,
                    invitationRepository,
                    checkInRepository,
                    tableRepository,
                    auditRepository,
                    authRepository
                ) as T
            }
        }
    }
}
