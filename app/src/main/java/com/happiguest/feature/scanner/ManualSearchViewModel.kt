package com.happiguest.feature.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.repository.InvitationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed interface ManualSearchState {
    data object Idle : ManualSearchState
    data object Loading : ManualSearchState
    data class Success(val invitations: List<Invitation>, val hasMore: Boolean) : ManualSearchState
    data object Empty : ManualSearchState
    data class Error(val message: String) : ManualSearchState
}

data class ManualSearchUiState(
    val query: String = "",
    val state: ManualSearchState = ManualSearchState.Idle,
    val isLoadingMore: Boolean = false,
    val appendErrorMessage: String? = null,
)

class ManualSearchViewModel(
    private val invitationRepository: InvitationRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ManualSearchUiState())
    val uiState: StateFlow<ManualSearchUiState> = _uiState.asStateFlow()
    private val searchQueries = MutableStateFlow("")
    private var loadMoreJob: Job? = null
    private var currentPage = 0
    private var currentLimit = SUGGESTION_LIMIT

    init {
        viewModelScope.launch {
            searchQueries.collectLatest { query ->
                delay(SEARCH_DEBOUNCE_MILLIS)
                currentPage = 0
                currentLimit = if (query.isBlank()) SUGGESTION_LIMIT else SEARCH_RESULT_LIMIT
                invitationRepository.searchInvitationsForCheckIn(query, page = 0, limit = currentLimit).fold(
                    onSuccess = { invitations ->
                        _uiState.update {
                            it.copy(
                                state = if (invitations.isEmpty()) ManualSearchState.Empty
                                    else ManualSearchState.Success(invitations, hasMore = invitations.size == currentLimit),
                                isLoadingMore = false,
                                appendErrorMessage = null,
                            )
                        }
                    },
                    onFailure = { error ->
                        _uiState.update {
                            it.copy(state = ManualSearchState.Error(error.message ?: "Recherche impossible"), isLoadingMore = false)
                        }
                    },
                )
            }
        }
    }

    fun updateQuery(query: String) {
        loadMoreJob?.cancel()
        currentPage = 0
        _uiState.update {
            it.copy(query = query, state = ManualSearchState.Loading, isLoadingMore = false, appendErrorMessage = null)
        }
        searchQueries.value = query.trim()
    }

    fun loadMore() {
        val current = _uiState.value.state as? ManualSearchState.Success ?: return
        if (!current.hasMore || _uiState.value.isLoadingMore) return
        val query = searchQueries.value
        val requestedPage = currentPage + 1
        _uiState.update { it.copy(isLoadingMore = true) }
        loadMoreJob = viewModelScope.launch {
            invitationRepository.searchInvitationsForCheckIn(query, requestedPage, currentLimit).fold(
                onSuccess = { nextPage ->
                    currentPage = requestedPage
                    _uiState.update { state ->
                        val latest = state.state as? ManualSearchState.Success
                        if (latest == null || state.query.trim() != query) {
                            state.copy(isLoadingMore = false)
                        } else {
                            val combined = (latest.invitations + nextPage).distinctBy { it.id }
                            state.copy(
                                state = ManualSearchState.Success(combined, hasMore = nextPage.size == currentLimit),
                                isLoadingMore = false,
                                appendErrorMessage = null,
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            appendErrorMessage = error.message ?: "Impossible de charger les résultats suivants",
                            isLoadingMore = false,
                        )
                    }
                },
            )
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 300L
        const val SUGGESTION_LIMIT = 10
        const val SEARCH_RESULT_LIMIT = 20
    }
}
