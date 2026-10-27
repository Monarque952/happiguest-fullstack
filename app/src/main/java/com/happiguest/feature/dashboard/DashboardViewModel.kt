package com.happiguest.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.happiguest.domain.model.CheckIn
import com.happiguest.domain.model.ConnectionState
import com.happiguest.domain.model.EventInfo
import com.happiguest.domain.model.Statistics
import com.happiguest.domain.model.User
import com.happiguest.domain.repository.AuthRepository
import com.happiguest.domain.repository.CheckInRepository
import com.happiguest.domain.repository.StatisticsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isStatisticsLoading: Boolean = false,
    val isCheckInsLoading: Boolean = false,
    val eventInfo: EventInfo = EventInfo(),
    val statistics: Statistics = Statistics(),
    val recentCheckIns: List<CheckIn> = emptyList(),
    val currentUser: User? = null,
    val connectionState: ConnectionState = ConnectionState.SERVER_UNAVAILABLE,
    val statisticsErrorMessage: String? = null,
    val checkInsErrorMessage: String? = null,
) {
    val isLoading: Boolean
        get() = isStatisticsLoading || isCheckInsLoading

    val errorMessage: String?
        get() = statisticsErrorMessage ?: checkInsErrorMessage
}

class DashboardViewModel(
    private val statisticsRepository: StatisticsRepository,
    private val checkInRepository: CheckInRepository,
    private val authRepository: AuthRepository,
    private val connectionState: Flow<ConnectionState>
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeData()
    }

    fun retry() {
        loadStatistics()
        loadCheckIns()
    }

    private fun observeData() {
        retry()

        viewModelScope.launch {
            statisticsRepository.observeStatistics().collect { stats ->
                _uiState.update { it.copy(statistics = stats) }
            }
        }

        viewModelScope.launch {
            checkInRepository.observeCheckIns().collect { checkIns ->
                _uiState.update { it.copy(recentCheckIns = checkIns.take(5)) }
            }
        }

        viewModelScope.launch {
            var previousUser: User? = null
            authRepository.observeCurrentUser().collect { user ->
                _uiState.update { it.copy(currentUser = user) }
                if (previousUser == null && user != null) {
                    retry()
                }
                previousUser = user
            }
        }
        viewModelScope.launch {
            connectionState.collect { state ->
                _uiState.update { it.copy(connectionState = state) }
            }
        }
    }

    private fun loadStatistics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isStatisticsLoading = true) }
            statisticsRepository.getStatistics().fold(
                onSuccess = { _uiState.update { it.copy(statisticsErrorMessage = null, isStatisticsLoading = false) } },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            statisticsErrorMessage = error.message ?: "Impossible de charger les statistiques.",
                            isStatisticsLoading = false,
                        )
                    }
                },
            )
        }
    }

    private fun loadCheckIns() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckInsLoading = true) }
            checkInRepository.getCheckIns().fold(
                onSuccess = { _uiState.update { it.copy(checkInsErrorMessage = null, isCheckInsLoading = false) } },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            checkInsErrorMessage = error.message ?: "Impossible de charger l'historique.",
                            isCheckInsLoading = false,
                        )
                    }
                },
            )
        }
    }

}
