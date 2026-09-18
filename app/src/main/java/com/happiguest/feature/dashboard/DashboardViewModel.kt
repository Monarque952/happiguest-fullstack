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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = false,
    val eventInfo: EventInfo = EventInfo(),
    val statistics: Statistics = Statistics(),
    val recentCheckIns: List<CheckIn> = emptyList(),
    val currentUser: User? = null,
    val connectionState: ConnectionState = ConnectionState.ONLINE
)

class DashboardViewModel(
    private val statisticsRepository: StatisticsRepository,
    private val checkInRepository: CheckInRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch { statisticsRepository.getStatistics() }
        viewModelScope.launch { checkInRepository.getCheckIns() }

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
            authRepository.observeCurrentUser().collect { user ->
                _uiState.update { it.copy(currentUser = user) }
            }
        }
    }

    fun toggleConnectionState() {
        _uiState.update {
            it.copy(
                connectionState = if (it.connectionState == ConnectionState.ONLINE) ConnectionState.OFFLINE else ConnectionState.ONLINE
            )
        }
    }
}
