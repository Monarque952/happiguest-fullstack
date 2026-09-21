package com.happiguest.feature.tables

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.happiguest.domain.model.EventTable
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.repository.AuditRepository
import com.happiguest.domain.repository.AuthRepository
import com.happiguest.domain.repository.InvitationRepository
import com.happiguest.domain.repository.TableRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TableListUiState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val tables: List<EventTable> = emptyList(),
    val errorMessage: String? = null
)

data class TableDetailUiState(
    val isLoading: Boolean = false,
    val table: EventTable? = null,
    val seatedInvitations: List<Invitation> = emptyList(),
    val errorMessage: String? = null
)

class TableViewModel(
    private val tableRepository: TableRepository,
    private val invitationRepository: InvitationRepository,
    private val auditRepository: AuditRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _listState = MutableStateFlow(TableListUiState())
    val listState: StateFlow<TableListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(TableDetailUiState())
    val detailState: StateFlow<TableDetailUiState> = _detailState.asStateFlow()
    private var cachedTables: List<EventTable> = emptyList()

    init {
        observeTables()
        loadTables()
    }

    fun loadTables() {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true) }
            tableRepository.getTables().fold(
                onSuccess = { all ->
                    cachedTables = all
                    emitFilteredTables(all)
                    _listState.update { it.copy(isLoading = false, errorMessage = null) }
                },
                onFailure = { error -> _listState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Impossible de charger les tables.") } },
            )
        }
    }

    private fun observeTables() {
        viewModelScope.launch {
            tableRepository.observeTables().collect { allTables ->
                cachedTables = allTables
                emitFilteredTables(allTables)
                _listState.update { it.copy(isLoading = false, errorMessage = null) }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _listState.update { it.copy(searchQuery = query) }
        emitFilteredTables(cachedTables)
    }

    private fun emitFilteredTables(allTables: List<EventTable>) {
        val q = _listState.value.searchQuery.trim().lowercase()
        val filtered = if (q.isBlank()) allTables else {
            allTables.filter { it.name.lowercase().contains(q) || it.notes.lowercase().contains(q) }
        }
        _listState.update { it.copy(tables = filtered) }
    }

    fun loadTableDetail(tableId: String) {
        viewModelScope.launch {
            _detailState.update { it.copy(isLoading = true) }
            val tableResult = tableRepository.getTableById(tableId)
            val table = tableResult.getOrNull()
            if (table != null) {
                val invsResult = invitationRepository.getInvitationsByTable(tableId)
                invsResult.fold(
                    onSuccess = { invs ->
                        _detailState.update {
                            it.copy(
                                isLoading = false,
                                table = table,
                                seatedInvitations = invs,
                                errorMessage = null,
                            )
                        }
                    },
                    onFailure = { error ->
                        _detailState.update {
                            it.copy(
                                isLoading = false,
                                table = table,
                                errorMessage = error.message ?: "Impossible de charger les invitations de cette table.",
                            )
                        }
                    },
                )
            } else {
                _detailState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Table introuvable"
                    )
                }
            }
        }
    }

    fun saveTable(
        id: String?,
        name: String,
        capacity: Int?,
        notes: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            if (authRepository.getCurrentUser()?.role?.canManageTables != true) {
                onError("Action non autorisée pour ce rôle.")
                return@launch
            }
            if (id.isNullOrBlank()) {
                val newTable = EventTable(
                    id = "tbl-${System.currentTimeMillis()}",
                    name = name.trim(),
                    capacity = capacity,
                    notes = notes.trim()
                )
                val result = tableRepository.createTable(newTable)
                result.fold(
                    onSuccess = { onSuccess() },
                    onFailure = { onError(it.message ?: "Erreur de création") }
                )
            } else {
                val existing = tableRepository.getTableById(id).getOrNull()
                if (existing != null) {
                    val updated = existing.copy(
                        name = name.trim(),
                        capacity = capacity,
                        notes = notes.trim()
                    )
                    val result = tableRepository.updateTable(updated)
                    result.fold(
                        onSuccess = {
                            loadTableDetail(id)
                            onSuccess()
                        },
                        onFailure = { onError(it.message ?: "Erreur de modification") }
                    )
                }
            }
        }
    }

    fun deleteTable(
        tableId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            if (authRepository.getCurrentUser()?.role?.canManageTables != true) {
                onError("Action non autorisée pour ce rôle.")
                return@launch
            }
            val result = tableRepository.deleteTable(tableId)
            result.fold(
                onSuccess = { onSuccess() },
                onFailure = { onError(it.message ?: "Erreur de suppression") }
            )
        }
    }
}
