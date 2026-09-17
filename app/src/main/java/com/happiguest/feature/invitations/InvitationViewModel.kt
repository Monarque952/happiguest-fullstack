package com.happiguest.feature.invitations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.happiguest.domain.model.AuditAction
import com.happiguest.domain.model.CheckIn
import com.happiguest.domain.model.EventTable
import com.happiguest.domain.model.Guest
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.InvitationType
import com.happiguest.domain.repository.AuditRepository
import com.happiguest.domain.repository.AuthRepository
import com.happiguest.domain.repository.CheckInRepository
import com.happiguest.domain.repository.InvitationRepository
import com.happiguest.domain.repository.TableRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InvitationListUiState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedStatusFilter: InvitationStatus? = null,
    val selectedTypeFilter: InvitationType? = null,
    val invitations: List<Invitation> = emptyList(),
    val errorMessage: String? = null
)

data class InvitationDetailUiState(
    val isLoading: Boolean = false,
    val invitation: Invitation? = null,
    val checkIns: List<CheckIn> = emptyList(),
    val errorMessage: String? = null
)

class InvitationViewModel(
    private val invitationRepository: InvitationRepository,
    private val tableRepository: TableRepository,
    private val checkInRepository: CheckInRepository,
    private val auditRepository: AuditRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _listState = MutableStateFlow(InvitationListUiState())
    val listState: StateFlow<InvitationListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(InvitationDetailUiState())
    val detailState: StateFlow<InvitationDetailUiState> = _detailState.asStateFlow()

    private val _availableTables = MutableStateFlow<List<EventTable>>(emptyList())
    val availableTables: StateFlow<List<EventTable>> = _availableTables.asStateFlow()

    init {
        loadInvitations()
        loadTables()
    }

    fun loadInvitations() {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true) }
            invitationRepository.observeInvitations().collect { allList ->
                filterAndEmitList(allList, _listState.value.searchQuery, _listState.value.selectedStatusFilter, _listState.value.selectedTypeFilter)
            }
        }
    }

    private fun loadTables() {
        viewModelScope.launch {
            tableRepository.observeTables().collect { tables ->
                _availableTables.value = tables
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _listState.update { it.copy(searchQuery = query) }
        applyCurrentFilters()
    }

    fun setStatusFilter(status: InvitationStatus?) {
        _listState.update { it.copy(selectedStatusFilter = status) }
        applyCurrentFilters()
    }

    fun setTypeFilter(type: InvitationType?) {
        _listState.update { it.copy(selectedTypeFilter = type) }
        applyCurrentFilters()
    }

    private fun applyCurrentFilters() {
        viewModelScope.launch {
            val all = invitationRepository.getInvitations().getOrDefault(emptyList())
            filterAndEmitList(all, _listState.value.searchQuery, _listState.value.selectedStatusFilter, _listState.value.selectedTypeFilter)
        }
    }

    private fun filterAndEmitList(
        all: List<Invitation>,
        query: String,
        status: InvitationStatus?,
        type: InvitationType?
    ) {
        val rawQuery = query
        val humanQuery = query.trim()
        val q = humanQuery.lowercase()
        val filtered = all.filter { inv ->
            val matchesQuery = if (humanQuery.isBlank()) {
                true
            } else {
                inv.qrValue == rawQuery ||
                inv.displayName.lowercase().contains(q) ||
                inv.tableName.lowercase().contains(q) ||
                inv.phone.contains(humanQuery) ||
                inv.guests.any { it.name.lowercase().contains(q) }
            }
            val matchesStatus = status == null || inv.computedStatus == status
            val matchesType = type == null || inv.type == type
            matchesQuery && matchesStatus && matchesType
        }
        _listState.update {
            it.copy(
                isLoading = false,
                invitations = filtered
            )
        }
    }

    fun loadInvitationDetail(invitationId: String) {
        viewModelScope.launch {
            _detailState.update { it.copy(isLoading = true) }
            val invResult = invitationRepository.getInvitationById(invitationId)
            val inv = invResult.getOrNull()
            if (inv != null) {
                val checkInsResult = checkInRepository.getCheckInsByInvitation(invitationId)
                val checkIns = checkInsResult.getOrDefault(emptyList())
                _detailState.update {
                    it.copy(
                        isLoading = false,
                        invitation = inv,
                        checkIns = checkIns
                    )
                }
            } else {
                _detailState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Invitation introuvable"
                    )
                }
            }
        }
    }

    fun saveInvitation(
        id: String?,
        qrValue: String,
        displayName: String,
        type: InvitationType,
        capacity: Int,
        tableId: String,
        tableName: String,
        phone: String,
        notes: String,
        guestNames: List<String>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (qrValue.isBlank()) {
            onError("Le QR code est obligatoire. Veuillez scanner un QR ou saisir un identifiant valide.")
            return
        }

        if (displayName.trim().isBlank()) {
            onError("Le libellé de l'invitation est obligatoire.")
            return
        }

        viewModelScope.launch {
            val user = authRepository.getCurrentUser()
            val allowed = if (id.isNullOrBlank()) {
                user?.role?.canCreateInvitation == true
            } else {
                user?.role?.canEditInvitation == true
            }
            if (!allowed) {
                onError("Action non autorisée pour ce rôle.")
                return@launch
            }
            val userId = user?.id ?: "agent-1"
            val userName = user?.displayName ?: "Opérateur"

            val effectiveCapacity = when (type) {
                InvitationType.SINGLE -> 1
                InvitationType.COUPLE -> 2
                InvitationType.GROUP -> capacity.coerceAtLeast(1)
            }

            // Ensure guest list matches capacity or names provided
            val filteredNames = guestNames.map { it.trim() }.filter { it.isNotBlank() }
            val guests = if (filteredNames.isEmpty()) {
                listOf(Guest(id = "g-${System.currentTimeMillis()}-0", invitationId = id ?: "", name = displayName.trim()))
            } else {
                filteredNames.mapIndexed { index, name ->
                    Guest(
                        id = "g-${System.currentTimeMillis()}-$index",
                        invitationId = id ?: "",
                        name = name
                    )
                }
            }

            if (id.isNullOrBlank()) {
                // Create with scanned / typed opaque QR
                val newInv = Invitation(
                    id = "inv-${System.currentTimeMillis()}",
                    qrValue = qrValue,
                    displayName = displayName.trim(),
                    type = type,
                    capacity = effectiveCapacity,
                    admittedCount = 0,
                    tableId = tableId,
                    tableName = tableName,
                    phone = phone.trim(),
                    notes = notes.trim(),
                    status = InvitationStatus.ACTIVE,
                    guests = guests
                )

                val result = invitationRepository.createInvitation(newInv)
                result.fold(
                    onSuccess = { created ->
                        auditRepository.recordLog(
                            userId = userId,
                            userName = userName,
                            action = AuditAction.INVITATION_CREATED,
                            invitationId = created.id,
                            invitationName = created.displayName,
                            description = "Création de l'invitation (${created.type.label}, ${created.capacity} pers.) avec QR: ${qrValue.take(12)}..."
                        )
                        onSuccess()
                    },
                    onFailure = { onError(it.message ?: "Erreur lors de la création") }
                )
            } else {
                // Update
                val existingResult = invitationRepository.getInvitationById(id)
                val existing = existingResult.getOrNull()
                if (existing != null) {
                    val updated = existing.copy(
                        qrValue = existing.qrValue,
                        displayName = displayName.trim(),
                        type = type,
                        capacity = effectiveCapacity,
                        tableId = tableId,
                        tableName = tableName,
                        phone = phone.trim(),
                        notes = notes.trim(),
                        guests = guests
                    )
                    val result = invitationRepository.updateInvitation(updated)
                    result.fold(
                        onSuccess = {
                            auditRepository.recordLog(
                                userId = userId,
                                userName = userName,
                                action = AuditAction.INVITATION_UPDATED,
                                invitationId = updated.id,
                                invitationName = updated.displayName,
                                description = "Mise à jour de l'invitation ${updated.displayName}"
                            )
                            loadInvitationDetail(id)
                            onSuccess()
                        },
                        onFailure = { onError(it.message ?: "Erreur de modification") }
                    )
                }
            }
        }
    }

    fun changeStatus(
        invitationId: String,
        newStatus: InvitationStatus,
        reason: String,
        onSuccess: () -> Unit
        , onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser()
            val allowed = when (newStatus) {
                InvitationStatus.CANCELLED -> user?.role?.canCancelInvitation == true
                InvitationStatus.BLOCKED -> user?.role?.canBlockInvitation == true
                else -> user?.role?.canBlockInvitation == true
            }
            if (!allowed) {
                onError("Action non autorisée pour ce rôle.")
                return@launch
            }
            if (reason.isBlank()) {
                onError("Le motif est obligatoire.")
                return@launch
            }
            val userId = user?.id ?: "agent-1"
            val userName = user?.displayName ?: "Opérateur"

            val result = invitationRepository.updateStatus(invitationId, newStatus)
            result.fold(
                onSuccess = { updated ->
                    val action = when (newStatus) {
                        InvitationStatus.BLOCKED -> AuditAction.INVITATION_BLOCKED
                        InvitationStatus.CANCELLED -> AuditAction.INVITATION_CANCELLED
                        else -> AuditAction.INVITATION_UNBLOCKED
                    }
                    auditRepository.recordLog(
                        userId = userId,
                        userName = userName,
                        action = action,
                        invitationId = updated.id,
                        invitationName = updated.displayName,
                        description = "Statut changé en ${newStatus.label}. Motif : $reason"
                    )
                    loadInvitationDetail(invitationId)
                    onSuccess()
                },
                onFailure = { }
            )
        }
    }

    fun deleteInvitation(
        invitationId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser()
            if (user?.role?.canDeleteInvitation != true) {
                onError("Action non autorisée pour ce rôle.")
                return@launch
            }
            val userId = user?.id ?: "agent-1"
            val userName = user?.displayName ?: "Opérateur"
            val inv = invitationRepository.getInvitationById(invitationId).getOrNull()

            val result = invitationRepository.deleteInvitation(invitationId)
            result.fold(
                onSuccess = {
                    if (inv != null) {
                        auditRepository.recordLog(
                            userId = userId,
                            userName = userName,
                            action = AuditAction.INVITATION_DELETED,
                            invitationId = inv.id,
                            invitationName = inv.displayName,
                            description = "Suppression définitive de l'invitation ${inv.displayName}"
                        )
                    }
                    onSuccess()
                },
                onFailure = { onError(it.message ?: "Erreur de suppression") }
            )
        }
    }

    companion object {
        fun provideFactory(
            invitationRepository: InvitationRepository,
            tableRepository: TableRepository,
            checkInRepository: CheckInRepository,
            auditRepository: AuditRepository,
            authRepository: AuthRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return InvitationViewModel(
                    invitationRepository,
                    tableRepository,
                    checkInRepository,
                    auditRepository,
                    authRepository
                ) as T
            }
        }
    }
}
