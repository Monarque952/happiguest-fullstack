package com.happiguest.data.fake

import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.InvitationType
import com.happiguest.domain.repository.InvitationRepository
import com.happiguest.domain.repository.TableRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FakeInvitationRepository(
    private val tableRepository: TableRepository
) : InvitationRepository {

    private val mutex = Mutex()
    private val _invitations = MutableStateFlow<List<Invitation>>(DemoData.initialInvitations())

    override fun observeInvitations(): Flow<List<Invitation>> = _invitations.asStateFlow()

    override suspend fun getInvitations(): Result<List<Invitation>> = mutex.withLock {
        Result.success(_invitations.value)
    }

    override suspend fun getInvitationById(id: String): Result<Invitation> = mutex.withLock {
        val invitation = _invitations.value.find { it.id == id }
        if (invitation != null) {
            Result.success(invitation)
        } else {
            Result.failure(NoSuchElementException("Invitation non trouvée (ID: $id)"))
        }
    }

    override suspend fun findByQr(qrValue: String): Result<Invitation?> = mutex.withLock {
        // Exact case-sensitive matching - no lowercase/uppercase or ignoreCase!
        val invitation = _invitations.value.find { it.qrValue == qrValue }
        Result.success(invitation)
    }

    override suspend fun searchInvitations(
        query: String,
        typeFilter: InvitationType?,
        statusFilter: InvitationStatus?
    ): Result<List<Invitation>> = mutex.withLock {
        val rawQuery = query
        val humanQuery = query.trim()
        val qLower = humanQuery.lowercase()
        val filtered = _invitations.value.filter { inv ->
            val matchesQuery = if (humanQuery.isBlank()) {
                true
            } else {
                // Exact match on QR or case-insensitive search on human-readable names/tables/phones
                inv.qrValue == rawQuery ||
                inv.displayName.lowercase().contains(qLower) ||
                inv.tableName.lowercase().contains(qLower) ||
                inv.phone.contains(humanQuery) ||
                inv.guests.any { it.name.lowercase().contains(qLower) }
            }
            val matchesType = typeFilter == null || inv.type == typeFilter
            val matchesStatus = statusFilter == null || inv.computedStatus == statusFilter
            matchesQuery && matchesType && matchesStatus
        }
        Result.success(filtered)
    }

    override suspend fun createInvitation(invitation: Invitation): Result<Invitation> = mutex.withLock {
        // Exact case-sensitive check for existing QR
        val existing = _invitations.value.find { it.qrValue == invitation.qrValue }
        if (existing != null) {
            return@withLock Result.failure(IllegalStateException("Ce QR code est déjà attribué à l'invitation '${existing.displayName}'."))
        }
        val newId = if (invitation.id.isBlank()) "inv-${System.currentTimeMillis()}" else invitation.id
        // Ensure all guests reference the newId
        val properGuests = invitation.guests.mapIndexed { index, guest ->
            guest.copy(
                id = if (guest.id.isBlank()) "g-$newId-$index" else guest.id,
                invitationId = newId
            )
        }
        val newInv = invitation.copy(
            id = newId,
            qrValue = invitation.qrValue,
            guests = properGuests,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        _invitations.value = listOf(newInv) + _invitations.value
        refreshTableCounts()
        Result.success(newInv)
    }

    override suspend fun updateInvitation(invitation: Invitation): Result<Invitation> = mutex.withLock {
        val current = _invitations.value
        val index = current.indexOfFirst { it.id == invitation.id }
        if (index != -1) {
            val updated = current.toMutableList()
            val existingInvitation = current[index]
            val existingGuestsById = existingInvitation.guests.associateBy { it.id }
            val properGuests = invitation.guests.mapIndexed { i, guest ->
                val stableExisting = existingGuestsById[guest.id] ?: existingInvitation.guests.getOrNull(i)
                guest.copy(
                    id = stableExisting?.id ?: "g-${invitation.id}-${System.nanoTime()}-$i",
                    invitationId = invitation.id
                )
            }
            val updatedInv = invitation.copy(
                qrValue = existingInvitation.qrValue,
                guests = properGuests,
                updatedAt = System.currentTimeMillis()
            )
            updated[index] = updatedInv
            _invitations.value = updated
            refreshTableCounts()
            Result.success(updatedInv)
        } else {
            Result.failure(NoSuchElementException("Impossible de modifier : invitation non trouvée (${invitation.id})"))
        }
    }

    override suspend fun updateStatus(id: String, newStatus: InvitationStatus): Result<Invitation> = mutex.withLock {
        val current = _invitations.value
        val index = current.indexOfFirst { it.id == id }
        if (index != -1) {
            val updated = current.toMutableList()
            val existing = updated[index]
            val updatedInv = existing.copy(
                status = newStatus,
                updatedAt = System.currentTimeMillis()
            )
            updated[index] = updatedInv
            _invitations.value = updated
            Result.success(updatedInv)
        } else {
            Result.failure(NoSuchElementException("Invitation non trouvée pour changer le statut: $id"))
        }
    }

    override suspend fun deleteInvitation(id: String): Result<Unit> = mutex.withLock {
        val current = _invitations.value
        if (current.any { it.id == id }) {
            _invitations.value = current.filterNot { it.id == id }
            refreshTableCounts()
            Result.success(Unit)
        } else {
            Result.failure(NoSuchElementException("Invitation introuvable pour suppression: $id"))
        }
    }

    override suspend fun getInvitationsByTable(tableId: String): Result<List<Invitation>> = mutex.withLock {
        val list = _invitations.value.filter { it.tableId == tableId }
        Result.success(list)
    }

    override suspend fun recordAdmission(invitationId: String, count: Int): Result<Invitation> = mutex.withLock {
        val current = _invitations.value
        val index = current.indexOfFirst { it.id == invitationId }
        if (index != -1) {
            val updated = current.toMutableList()
            val existing = updated[index]
            if (existing.status == InvitationStatus.BLOCKED || existing.status == InvitationStatus.CANCELLED) {
                return@withLock Result.failure(IllegalStateException("Cette invitation ne peut pas être consommée dans son statut actuel."))
            }
            if (count < 1) {
                return@withLock Result.failure(IllegalArgumentException("Le nombre admis doit être positif."))
            }
            val newAdmitted = existing.admittedCount + count
            if (newAdmitted > existing.capacity) {
                return@withLock Result.failure(IllegalStateException("Capacité dépassée."))
            }
            val newStatus = if (newAdmitted >= existing.capacity) {
                InvitationStatus.USED
            } else {
                InvitationStatus.PARTIALLY_USED
            }
            val updatedInv = existing.copy(
                admittedCount = newAdmitted,
                status = if (existing.status == InvitationStatus.BLOCKED || existing.status == InvitationStatus.CANCELLED) existing.status else newStatus,
                updatedAt = System.currentTimeMillis()
            )
            updated[index] = updatedInv
            _invitations.value = updated
            refreshTableCounts()
            Result.success(updatedInv)
        } else {
            Result.failure(NoSuchElementException("Invitation introuvable pour l'admission: $invitationId"))
        }
    }

    override suspend fun reverseAdmission(invitationId: String, count: Int): Result<Invitation> = mutex.withLock {
        val current = _invitations.value
        val index = current.indexOfFirst { it.id == invitationId }
        if (index != -1) {
            val updated = current.toMutableList()
            val existing = updated[index]
            val newAdmitted = (existing.admittedCount - count).coerceAtLeast(0)
            val newStatus = when {
                existing.status == InvitationStatus.BLOCKED || existing.status == InvitationStatus.CANCELLED -> existing.status
                newAdmitted == 0 -> InvitationStatus.ACTIVE
                newAdmitted < existing.capacity -> InvitationStatus.PARTIALLY_USED
                else -> InvitationStatus.USED
            }
            val updatedInv = existing.copy(
                admittedCount = newAdmitted,
                status = newStatus,
                updatedAt = System.currentTimeMillis()
            )
            updated[index] = updatedInv
            _invitations.value = updated
            refreshTableCounts()
            Result.success(updatedInv)
        } else {
            Result.failure(NoSuchElementException("Invitation introuvable pour réversion: $invitationId"))
        }
    }

    override suspend fun resetDemoData(): Result<Unit> = mutex.withLock {
        _invitations.value = DemoData.initialInvitations()
        refreshTableCounts()
        Result.success(Unit)
    }

    private suspend fun refreshTableCounts() {
        val tables = tableRepository.getTables().getOrDefault(emptyList())
        for (table in tables) {
            val tableInvs = _invitations.value.filter { it.tableId == table.id }
            val count = tableInvs.size
            val assigned = tableInvs.sumOf { it.capacity }
            tableRepository.updateTableCounts(table.id, count, assigned)
        }
    }

}
