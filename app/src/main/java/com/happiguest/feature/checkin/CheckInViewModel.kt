package com.happiguest.feature.checkin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.happiguest.domain.model.CheckIn
import com.happiguest.domain.model.CheckInStatus
import com.happiguest.domain.repository.AuditRepository
import com.happiguest.domain.repository.CheckInRepository
import com.happiguest.domain.repository.InvitationRepository
import com.happiguest.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CheckInListUiState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedStatusFilter: CheckInStatus? = null,
    val checkIns: List<CheckIn> = emptyList(),
    val selectedCheckIn: CheckIn? = null,
    val actionMessage: String? = null,
    val errorMessage: String? = null
)

class CheckInViewModel(
    private val checkInRepository: CheckInRepository,
    private val invitationRepository: InvitationRepository,
    private val auditRepository: AuditRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckInListUiState())
    val uiState: StateFlow<CheckInListUiState> = _uiState.asStateFlow()

    init {
        observeCheckIns()
        loadCheckIns()
    }

    fun loadCheckIns() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            checkInRepository.getCheckIns().fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false, errorMessage = null) } },
                onFailure = { error -> _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Impossible de charger l'historique.") } },
            )
        }
    }

    private fun observeCheckIns() {
        viewModelScope.launch {
            checkInRepository.observeCheckIns().collect { all ->
                filterAndEmit(all, _uiState.value.searchQuery, _uiState.value.selectedStatusFilter)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun setStatusFilter(status: CheckInStatus?) {
        _uiState.update { it.copy(selectedStatusFilter = status) }
        applyFilters()
    }

    fun selectCheckIn(id: String) {
        val found = _uiState.value.checkIns.find { it.id == id }
        _uiState.update { it.copy(selectedCheckIn = found) }
    }

    fun reverseCheckIn(
        checkInId: String,
        reason: String,
        agentId: String,
        agentName: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            if (authRepository.getCurrentUser()?.role?.canReverseCheckIn != true) {
                onError("Action non autorisée pour ce rôle.")
                return@launch
            }
            if (reason.isBlank()) {
                onError("Le motif est obligatoire.")
                return@launch
            }
            _uiState.update { it.copy(isLoading = true) }
            val result = checkInRepository.reverseCheckIn(
                checkInId = checkInId,
                reason = reason,
                agentId = agentId,
                agentName = agentName
            )
            result.fold(
                onSuccess = { reversed ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            selectedCheckIn = reversed,
                            actionMessage = "Passage annulé avec succès"
                        )
                    }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            actionMessage = err.message ?: "Échec de l'annulation"
                        )
                    }
                    onError(err.message ?: "Échec de l'annulation")
                }
            )
        }
    }

    private fun applyFilters() {
        viewModelScope.launch {
            checkInRepository.getCheckIns().fold(
                onSuccess = { all -> filterAndEmit(all, _uiState.value.searchQuery, _uiState.value.selectedStatusFilter) },
                onFailure = { error -> _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Impossible de charger l'historique.") } },
            )
        }
    }

    private fun filterAndEmit(
        all: List<CheckIn>,
        query: String,
        status: CheckInStatus?
    ) {
        val q = query.trim().lowercase()
        val filtered = all.filter { chk ->
            val matchesQuery = if (q.isBlank()) true else {
                chk.invitationName.lowercase().contains(q) ||
                        chk.agentName.lowercase().contains(q) ||
                        (chk.tableName?.lowercase()?.contains(q) == true) ||
                        (chk.refusalReason?.lowercase()?.contains(q) == true)
            }
            val matchesStatus = status == null || chk.status == status
            matchesQuery && matchesStatus
        }
        _uiState.update {
            it.copy(
                isLoading = false,
                checkIns = filtered,
            )
        }
    }
}
