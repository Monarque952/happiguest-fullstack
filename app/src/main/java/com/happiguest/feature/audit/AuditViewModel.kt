package com.happiguest.feature.audit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.happiguest.domain.model.AuditAction
import com.happiguest.domain.model.AuditLog
import com.happiguest.domain.repository.AuditRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuditLogUiState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedActionFilter: AuditAction? = null,
    val logs: List<AuditLog> = emptyList()
)

class AuditViewModel(
    private val auditRepository: AuditRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuditLogUiState())
    val uiState: StateFlow<AuditLogUiState> = _uiState.asStateFlow()

    init {
        loadLogs()
    }

    fun loadLogs() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            auditRepository.observeAuditLogs().collect { allLogs ->
                filterAndEmit(allLogs, _uiState.value.searchQuery, _uiState.value.selectedActionFilter)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun setActionFilter(action: AuditAction?) {
        _uiState.update { it.copy(selectedActionFilter = action) }
        applyFilters()
    }

    private fun applyFilters() {
        viewModelScope.launch {
            val all = auditRepository.getAuditLogs().getOrDefault(emptyList())
            filterAndEmit(all, _uiState.value.searchQuery, _uiState.value.selectedActionFilter)
        }
    }

    private fun filterAndEmit(
        all: List<AuditLog>,
        query: String,
        action: AuditAction?
    ) {
        val q = query.trim().lowercase()
        val filtered = all.filter { log ->
            val matchesQuery = if (q.isBlank()) true else {
                log.userName.lowercase().contains(q) ||
                        log.description.lowercase().contains(q) ||
                        (log.invitationName?.lowercase()?.contains(q) == true)
            }
            val matchesAction = action == null || log.action == action
            matchesQuery && matchesAction
        }
        _uiState.update {
            it.copy(
                isLoading = false,
                logs = filtered
            )
        }
    }

    companion object {
        fun provideFactory(auditRepository: AuditRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuditViewModel(auditRepository) as T
                }
            }
    }
}
