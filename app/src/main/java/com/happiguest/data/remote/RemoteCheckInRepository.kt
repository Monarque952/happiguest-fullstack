package com.happiguest.data.remote

import com.happiguest.domain.model.CheckIn
import com.happiguest.domain.model.CheckInResult
import com.happiguest.domain.model.CheckInStatus
import com.happiguest.domain.repository.CheckInRepository
import com.happiguest.domain.repository.InvitationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class RemoteCheckInRepository(
    private val client: RemoteHttpClient,
    private val invitationRepository: InvitationRepository,
) : CheckInRepository {
    private val checkIns = MutableStateFlow<List<CheckIn>>(emptyList())

    override fun observeCheckIns(): Flow<List<CheckIn>> = checkIns.asStateFlow()

    override suspend fun getCheckIns(): Result<List<CheckIn>> = runCatching {
        fetchAllPages { page ->
            client.get("api/v1/check-ins", mapOf("page" to page.toString(), "size" to PAGE_SIZE.toString()))
        }.map { it.toDomain() }.also { checkIns.value = it }
    }

    override suspend fun getCheckInsByInvitation(invitationId: String): Result<List<CheckIn>> =
        getCheckIns().map { list -> list.filter { it.invitationId == invitationId } }

    override suspend fun performCheckIn(
        qrValue: String,
        countToAdmit: Int,
        agentId: String,
        agentName: String,
        idempotencyKey: String,
        notes: String?,
    ): CheckInResult {
        if (qrValue.isCanonicalAccessUrl()) return performUnifiedQrCheckIn(qrValue, countToAdmit, agentName, idempotencyKey, notes)
        val invitation = invitationRepository.findByQr(qrValue).getOrElse { return it.toCheckInResult() }
            ?: return CheckInResult.UnknownInvitation(qrValue)
        return submitCheckIn(invitation.id, invitation, countToAdmit, agentName, idempotencyKey, notes)
    }

    private suspend fun performUnifiedQrCheckIn(
        qrContent: String,
        count: Int,
        agentName: String,
        idempotencyKey: String,
        notes: String?,
    ): CheckInResult {
        val eventId = client.eventContext.value ?: return CheckInResult.Unauthorized("Sélectionnez un événement avant de scanner.")
        val decision = runCatching {
            client.post<AccessDecisionDto>("api/v1/events/$eventId/access/resolve-qr", AccessResolveRequestDto(qrContent))
        }.getOrElse { return it.toCheckInResult() }
        val invitation = decision.toInvitation(qrContent)
            ?: return CheckInResult.AccessDenied(decision.reason ?: "QR refusé par le serveur.")
        if (decision.decision != "ADMIT") return CheckInResult.AccessDenied(decision.reason ?: "Accès non autorisé.")
        val response = runCatching {
            client.post<CheckInResponseDto>(
                "api/v1/events/$eventId/access/check-in",
                AccessCheckInRequestDto(qrContent, count, deviceId = "android", clientRequestId = idempotencyKey),
                idempotencyKey = idempotencyKey,
            )
        }.recoverCatching { error ->
            if (error is RemoteNetworkException) {
                client.post<CheckInResponseDto>(
                    "api/v1/events/$eventId/access/check-in",
                    AccessCheckInRequestDto(qrContent, count, deviceId = "android", clientRequestId = idempotencyKey),
                    idempotencyKey = idempotencyKey,
                )
            } else {
                throw error
            }
        }.getOrElse { return it.toCheckInResult(invitation) }
        val checkIn = CheckIn(response.checkInId, response.invitationId, invitation.displayName, response.persons, "", agentName, response.createdAt.toEpochMillis(), CheckInStatus.ACCEPTED, notes = notes)
        checkIns.value = listOf(checkIn) + checkIns.value.filterNot { it.id == checkIn.id }
        return CheckInResult.Success(checkIn, invitation, "Entrée enregistrée.")
    }

    override suspend fun performManualCheckIn(
        invitationId: String,
        countToAdmit: Int,
        agentId: String,
        agentName: String,
        idempotencyKey: String,
        notes: String?,
    ): CheckInResult {
        val invitation = invitationRepository.getInvitationById(invitationId).getOrElse { return it.toCheckInResult() }
        return submitCheckIn(invitationId, invitation, countToAdmit, agentName, idempotencyKey, notes)
    }

    private suspend fun submitCheckIn(
        invitationId: String,
        invitation: com.happiguest.domain.model.Invitation,
        count: Int,
        agentName: String,
        idempotencyKey: String,
        notes: String?,
    ): CheckInResult {
        val body = CheckInRequestDto(invitationId, count, deviceId = "android")
        val response = runCatching {
            client.post<CheckInResponseDto>("api/v1/check-ins", body, idempotencyKey = idempotencyKey)
        }.recoverCatching { error ->
            if (error is RemoteNetworkException) {
                client.post<CheckInResponseDto>("api/v1/check-ins", body, idempotencyKey = idempotencyKey)
            } else {
                throw error
            }
        }.getOrElse { return it.toCheckInResult(invitation) }
        val updated = invitationRepository.getInvitationById(invitationId).getOrElse { invitation }
        val checkIn = CheckIn(
            id = response.checkInId,
            invitationId = response.invitationId,
            invitationName = invitation.displayName,
            countAdmitted = response.persons,
            agentId = "",
            agentName = agentName,
            timestamp = response.createdAt.toEpochMillis(),
            status = CheckInStatus.ACCEPTED,
            notes = notes,
        )
        checkIns.value = listOf(checkIn) + checkIns.value.filterNot { it.id == checkIn.id }
        return CheckInResult.Success(checkIn, updated, "Entrée enregistrée.")
    }

    override suspend fun recordRefusal(
        qrValue: String,
        reason: String,
        agentId: String,
        agentName: String,
        idempotencyKey: String,
        invitationId: String?,
        invitationName: String?,
    ): Result<CheckIn> {
        val body = RefusalRequestDto(invitationId, qrValue.takeIf(String::isNotBlank), reason, "android")
        return runCatching {
            val response = client.post<RefusalResponseDto>("api/v1/access-refusals", body, idempotencyKey = idempotencyKey)
            CheckIn(
                id = response.refusalId,
                invitationId = invitationId,
                invitationName = invitationName.orEmpty(),
                countAdmitted = 0,
                agentId = "",
                agentName = agentName,
                timestamp = response.createdAt.toEpochMillis(),
                status = CheckInStatus.REFUSED,
                refusalReason = reason,
            )
        }
    }

    override suspend fun reverseCheckIn(
        checkInId: String,
        reason: String,
        agentId: String,
        agentName: String,
    ): Result<CheckIn> = runCatching {
        client.post<Map<String, Boolean>>("api/v1/check-ins/${checkInId}/reverse", ReverseRequestDto(reason))
        val original = getCheckIns().getOrThrow().firstOrNull { it.id == checkInId }
            ?: CheckIn(checkInId, null, "", 0, "", agentName)
        original.copy(status = CheckInStatus.REVERSED, notes = reason)
    }

    override suspend fun searchCheckIns(query: String, statusFilter: CheckInStatus?): Result<List<CheckIn>> =
        getCheckIns().map { list ->
            list.filter { checkIn ->
                (query.isBlank() || checkIn.invitationName.contains(query, true) || checkIn.agentName.contains(query, true)) &&
                    (statusFilter == null || checkIn.status == statusFilter)
            }
        }

    override suspend fun resetDemoData(): Result<Unit> =
        Result.failure(UnsupportedOperationException("Les données de démonstration sont désactivées."))

    override suspend fun clearCachedData() {
        checkIns.value = emptyList()
    }

    private fun CheckInHistoryDto.toDomain(): CheckIn = CheckIn(
        id = id,
        invitationId = invitationId,
        invitationName = invitationName ?: invitationId,
        countAdmitted = persons,
        agentId = agentUserId,
        agentName = agentName ?: agentUserId,
        timestamp = createdAt.toEpochMillis(),
        status = if (reversedAt == null) CheckInStatus.ACCEPTED else CheckInStatus.REVERSED,
        tableName = tableName,
        notes = reverseReason,
    )

    private fun Throwable.toCheckInResult(invitation: com.happiguest.domain.model.Invitation? = null): CheckInResult {
        return when (this) {
            is RemoteNetworkException -> CheckInResult.NetworkError(message ?: "Erreur réseau.")
            is RemoteApiException -> when (code) {
                "ALREADY_USED" -> invitation?.let { CheckInResult.AlreadyUsed(it) } ?: CheckInResult.ServerError(message = message)
                "CAPACITY_EXCEEDED" -> invitation?.let { CheckInResult.CapacityExceeded(it, 0, it.remainingCount) } ?: CheckInResult.ServerError(message = message)
                "BLOCKED" -> invitation?.let { CheckInResult.Blocked(it) } ?: CheckInResult.ServerError(message = message)
                "CANCELLED" -> invitation?.let { CheckInResult.Cancelled(it) } ?: CheckInResult.ServerError(message = message)
                "FORBIDDEN", "UNAUTHORIZED", "ACCOUNT_DISABLED" -> CheckInResult.Unauthorized(message)
                "CONFLICT", "IDEMPOTENCY_CONFLICT" -> CheckInResult.Conflict(message)
                else -> CheckInResult.ServerError(message, statusCode)
            }
            else -> CheckInResult.ServerError(message ?: "Erreur serveur.")
        }
    }

    private suspend fun fetchAllPages(
        fetch: suspend (page: Int) -> List<CheckInHistoryDto>,
    ): List<CheckInHistoryDto> {
        val result = mutableListOf<CheckInHistoryDto>()
        var page = 0
        while (true) {
            val current = fetch(page)
            result += current
            if (current.size < PAGE_SIZE) return result
            page++
        }
    }

    private companion object {
        const val PAGE_SIZE = 100
    }

    private fun String.isCanonicalAccessUrl(): Boolean = startsWith("https://") && "/i/" in this

    private fun AccessDecisionDto.toInvitation(qrValue: String): com.happiguest.domain.model.Invitation? {
        val id = invitationId ?: return null
        return com.happiguest.domain.model.Invitation(
            id = id,
            qrValue = qrValue,
            displayName = displayName.orEmpty(),
            type = com.happiguest.domain.model.InvitationType.GROUP,
            capacity = capacity ?: 0,
            admittedCount = admittedCount ?: 0,
            status = when (invitationStatus) {
                "BLOCKED" -> com.happiguest.domain.model.InvitationStatus.BLOCKED
                "CANCELLED" -> com.happiguest.domain.model.InvitationStatus.CANCELLED
                "USED" -> com.happiguest.domain.model.InvitationStatus.USED
                "PARTIALLY_USED" -> com.happiguest.domain.model.InvitationStatus.PARTIALLY_USED
                else -> com.happiguest.domain.model.InvitationStatus.ACTIVE
            },
        )
    }
}
