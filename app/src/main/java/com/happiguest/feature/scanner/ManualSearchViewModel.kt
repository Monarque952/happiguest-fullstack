package com.happiguest.feature.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.repository.InvitationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ManualSearchState {
    data object Idle : ManualSearchState
    data object Loading : ManualSearchState
    data class Success(val invitations: List<Invitation>) : ManualSearchState
    data object Empty : ManualSearchState
    data class Error(val message: String) : ManualSearchState
}

data class ManualSearchUiState(
    val query: String = "",
    val state: ManualSearchState = ManualSearchState.Idle
)

class ManualSearchViewModel(
    private val invitationRepository: InvitationRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ManualSearchUiState())
    val uiState: StateFlow<ManualSearchUiState> = _uiState.asStateFlow()
    private var searchJob: Job? = null

    init {
        updateQuery("")
    }

    fun updateQuery(query: String) {
        _uiState.update { it.copy(query = query, state = ManualSearchState.Loading) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            val result = if (query.trim().isEmpty()) {
                invitationRepository.getInvitations().map { it.take(10) }
            } else {
                invitationRepository.searchInvitations(query)
            }
            result.fold(
                onSuccess = { invitations ->
                    _uiState.update {
                        it.copy(state = if (invitations.isEmpty()) ManualSearchState.Empty else ManualSearchState.Success(invitations))
                    }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(state = ManualSearchState.Error(error.message ?: "Recherche impossible")) }
                }
            )
        }
    }
}
