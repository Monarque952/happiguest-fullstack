package com.happiguest.data.fake

import com.happiguest.domain.model.AuditAction
import com.happiguest.domain.model.CheckIn
import com.happiguest.domain.model.CheckInResult
import com.happiguest.domain.model.CheckInStatus
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.repository.AuditRepository
import com.happiguest.domain.repository.CheckInRepository
import com.happiguest.domain.repository.InvitationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FakeCheckInRepository(
    private val invitationRepository: InvitationRepository,
    private val auditRepository: AuditRepository
) : CheckInRepository {

    private val mutex = Mutex()
    private val _checkIns = MutableStateFlow<List<CheckIn>>(DemoData.initialCheckIns())

    override fun observeCheckIns(): Flow<List<CheckIn>> = _checkIns.asStateFlow()

    override suspend fun getCheckIns(): Result<List<CheckIn>> = mutex.withLock {
        Result.success(_checkIns.value)
    }

    override suspend fun getCheckInsByInvitation(invitationId: String): Result<List<CheckIn>> = mutex.withLock {
        val filtered = _checkIns.value.filter { it.invitationId == invitationId }
        Result.success(filtered)
    }

    override suspend fun performCheckIn(
        qrValue: String,
        countToAdmit: Int,
        agentId: String,
        agentName: String,
        idempotencyKey: String,
        notes: String?
    ): CheckInResult = mutex.withLock {
        val invResult = invitationRepository.findByQr(qrValue)
        val initialInv = invResult.getOrNull()
        if (initialInv == null) {
            recordRefusalInternal(
                qrValue = qrValue,
                reason = "QR code inconnu",
                agentId = agentId,
                agentName = agentName
            )
            auditRepository.recordLog(
                userId = agentId,
                userName = agentName,
                action = AuditAction.UNKNOWN_QR_SCANNED,
                description = "Tentative de check-in avec QR inconnu: ${qrValue.take(12)}..."
            )
            return@withLock CheckInResult.UnknownInvitation(qrValue)
        }

        return@withLock executeAtomicAdmission(initialInv.id, countToAdmit, agentId, agentName, notes)
    }

    override suspend fun performManualCheckIn(
        invitationId: String,
        countToAdmit: Int,
        agentId: String,
        agentName: String,
        idempotencyKey: String,
        notes: String?
    ): CheckInResult = mutex.withLock {
        return@withLock executeAtomicAdmission(invitationId, countToAdmit, agentId, agentName, notes)
    }

    private suspend fun executeAtomicAdmission(
        invitationId: String,
        countToAdmit: Int,
        agentId: String,
        agentName: String,
        notes: String?
    ): CheckInResult {
        // ALWAYS retrieve fresh state under the mutex lock!
        val inv = invitationRepository.getInvitationById(invitationId).getOrNull()
            ?: return CheckInResult.Error("Invitation introuvable ($invitationId)")

        if (inv.status == InvitationStatus.BLOCKED) {
            recordRefusalInternal(
                qrValue = inv.qrValue,
                reason = "Invitation bloquée",
                agentId = agentId,
                agentName = agentName,
                invitationId = inv.id,
                invitationName = inv.displayName
            )
            return CheckInResult.Blocked(inv)
        }

        if (inv.status == InvitationStatus.CANCELLED) {
            recordRefusalInternal(
                qrValue = inv.qrValue,
                reason = "Invitation annulée",
                agentId = agentId,
                agentName = agentName,
                invitationId = inv.id,
                invitationName = inv.displayName
            )
            return CheckInResult.Cancelled(inv)
        }

        if (inv.isFullyUsed) {
            val lastCheckIn = _checkIns.value.firstOrNull { it.invitationId == inv.id && it.status == CheckInStatus.ACCEPTED }
            recordRefusalInternal(
                qrValue = inv.qrValue,
                reason = "Invitation déjà entièrement utilisée (${inv.admittedCount}/${inv.capacity})",
                agentId = agentId,
                agentName = agentName,
                invitationId = inv.id,
                invitationName = inv.displayName
            )
            return CheckInResult.AlreadyUsed(inv, lastCheckIn?.timestamp)
        }

        if (countToAdmit < 1 || countToAdmit > inv.remainingCount) {
            return CheckInResult.CapacityExceeded(inv, countToAdmit, inv.remainingCount)
        }

        // Execute atomic admission on repository
        val updatedInvResult = invitationRepository.recordAdmission(inv.id, countToAdmit)
        val updatedInv = updatedInvResult.getOrElse {
            return CheckInResult.Error("Erreur lors de la mise à jour de l'invitation: ${it.message}")
        }

        val checkIn = CheckIn(
            id = "chk-${System.currentTimeMillis()}-${(100..999).random()}",
            invitationId = updatedInv.id,
            invitationName = updatedInv.displayName,
            countAdmitted = countToAdmit,
            agentId = agentId,
            agentName = agentName,
            timestamp = System.currentTimeMillis(),
            status = CheckInStatus.ACCEPTED,
            tableName = updatedInv.tableName,
            notes = notes
        )

        _checkIns.value = listOf(checkIn) + _checkIns.value

        auditRepository.recordLog(
            userId = agentId,
            userName = agentName,
            action = AuditAction.CHECKIN_CREATED,
            invitationId = updatedInv.id,
            invitationName = updatedInv.displayName,
            description = "Entrée validée pour $countToAdmit personne(s) (${updatedInv.tableName})"
        )

        return CheckInResult.Success(
            checkIn = checkIn,
            updatedInvitation = updatedInv,
            message = "Entrée confirmée pour $countToAdmit personne(s)"
        )
    }

    private fun recordRefusalInternal(
        qrValue: String,
        reason: String,
        agentId: String,
        agentName: String,
        invitationId: String? = null,
        invitationName: String? = null
    ): CheckIn {
        val checkIn = CheckIn(
            id = "chk-${System.currentTimeMillis()}-${(100..999).random()}",
            invitationId = invitationId,
            invitationName = invitationName ?: "Inconnu",
            countAdmitted = 0,
            agentId = agentId,
            agentName = agentName,
            timestamp = System.currentTimeMillis(),
            status = CheckInStatus.REFUSED,
            refusalReason = reason,
            notes = "Refus enregistré: $reason"
        )
        _checkIns.value = listOf(checkIn) + _checkIns.value
        return checkIn
    }

    override suspend fun recordRefusal(
        qrValue: String,
        reason: String,
        agentId: String,
        agentName: String,
        idempotencyKey: String,
        invitationId: String?,
        invitationName: String?
    ): Result<CheckIn> = mutex.withLock {
        val checkIn = recordRefusalInternal(qrValue, reason, agentId, agentName, invitationId, invitationName)
        Result.success(checkIn)
    }

    override suspend fun reverseCheckIn(
        checkInId: String,
        reason: String,
        agentId: String,
        agentName: String
    ): Result<CheckIn> = mutex.withLock {
        val current = _checkIns.value
        val index = current.indexOfFirst { it.id == checkInId }
        if (index == -1) {
            return@withLock Result.failure(NoSuchElementException("Check-in non trouvé: $checkInId"))
        }
        val target = current[index]
        if (target.status != CheckInStatus.ACCEPTED) {
            return@withLock Result.failure(IllegalStateException("Ce check-in n'est pas dans un statut actif pouvant être annulé."))
        }
        val invId = target.invitationId
        if (invId != null && target.countAdmitted > 0) {
            invitationRepository.reverseAdmission(invId, target.countAdmitted)
        }
        val reversedCheckIn = target.copy(
            status = CheckInStatus.REVERSED,
            notes = (target.notes?.let { "$it | " } ?: "") + "Annulé par $agentName: $reason"
        )
        val updated = current.toMutableList()
        updated[index] = reversedCheckIn
        _checkIns.value = updated

        auditRepository.recordLog(
            userId = agentId,
            userName = agentName,
            action = AuditAction.CHECKIN_REVERSED,
            invitationId = invId,
            invitationName = target.invitationName,
            description = "Entrée annulée (${target.countAdmitted} pers.): $reason"
        )

        Result.success(reversedCheckIn)
    }

    override suspend fun searchCheckIns(
        query: String,
        statusFilter: CheckInStatus?
    ): Result<List<CheckIn>> = mutex.withLock {
        val q = query.trim().lowercase()
        val filtered = _checkIns.value.filter { chk ->
            val matchesQuery = if (q.isBlank()) true else {
                chk.invitationName.lowercase().contains(q) ||
                        chk.agentName.lowercase().contains(q) ||
                        (chk.tableName?.lowercase()?.contains(q) == true) ||
                        (chk.refusalReason?.lowercase()?.contains(q) == true)
            }
            val matchesStatus = statusFilter == null || chk.status == statusFilter
            matchesQuery && matchesStatus
        }
        Result.success(filtered)
    }

    override suspend fun resetDemoData(): Result<Unit> = mutex.withLock {
        _checkIns.value = DemoData.initialCheckIns()
        Result.success(Unit)
    }

}
