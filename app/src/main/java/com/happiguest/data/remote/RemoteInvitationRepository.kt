package com.happiguest.data.remote

import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.InvitationType
import com.happiguest.domain.model.Guest
import com.happiguest.domain.repository.InvitationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class RemoteInvitationRepository(private val client: RemoteHttpClient) : InvitationRepository {
    private val invitations = MutableStateFlow<List<Invitation>>(emptyList())

    override fun observeInvitations(): Flow<List<Invitation>> = invitations.asStateFlow()
    override suspend fun getInvitations(): Result<List<Invitation>> = searchInvitations("")

    override suspend fun getInvitationById(id: String): Result<Invitation> = runCatchingCancellable {
        client.get<InvitationDto>("api/v1/invitations/${id}").toDomainInvitation().also { replace(it) }
    }

    override suspend fun findByQr(qrValue: String): Result<Invitation?> = runCatchingCancellable {
        client.post<InvitationDto>("api/v1/invitations/resolve", ResolveQrRequestDto(qrValue)).toDomainInvitation().also { replace(it) }
    }.recoverCatching { error ->
        if (error is RemoteApiException && error.code == "UNKNOWN_INVITATION") null else throw error
    }

    override suspend fun searchInvitations(
        query: String,
        typeFilter: InvitationType?,
        statusFilter: InvitationStatus?,
    ): Result<List<Invitation>> = runCatchingCancellable {
        fetchAllPages { page ->
            client.get(
                "api/v1/invitations",
                mapOf("query" to query, "page" to page.toString(), "size" to PAGE_SIZE.toString()),
            )
        }.map { it.toDomainInvitation() }.filter { invitation ->
            (typeFilter == null || invitation.type == typeFilter) &&
                (statusFilter == null || invitation.status == statusFilter)
        }.also { invitations.value = it }
    }

    override suspend fun searchInvitationsForCheckIn(query: String, page: Int, limit: Int): Result<List<Invitation>> = runCatchingCancellable {
        client.get<List<InvitationDto>>(
            "api/v1/invitations",
            mapOf(
                "query" to query,
                "page" to page.coerceAtLeast(0).toString(),
                "size" to limit.coerceIn(1, PAGE_SIZE).toString(),
            ),
        ).map { it.toDomainInvitation() }
    }

    override suspend fun createInvitation(invitation: Invitation): Result<Invitation> = runCatchingCancellable {
        val body = InvitationRequestDto(
            qrValue = invitation.qrValue,
            displayName = invitation.displayName,
            type = invitation.type.name,
            capacity = invitation.capacity,
            tableId = invitation.tableId.ifBlank { null },
            phone = invitation.phone.ifBlank { null },
            notes = invitation.notes.ifBlank { null },
            guests = invitation.guests.map(Guest::toRequestDto),
        )
        client.post<InvitationDto>("api/v1/invitations", body).toDomainInvitation().also { replace(it) }
    }

    override suspend fun updateInvitation(invitation: Invitation): Result<Invitation> = runCatchingCancellable {
        val body = InvitationRequestDto(
            displayName = invitation.displayName,
            type = invitation.type.name,
            capacity = invitation.capacity,
            tableId = invitation.tableId.ifBlank { null },
            phone = invitation.phone.ifBlank { null },
            notes = invitation.notes.ifBlank { null },
            guests = invitation.guests.map(Guest::toRequestDto),
        )
        client.patch<InvitationDto>("api/v1/invitations/${invitation.id}", body).toDomainInvitation().also { replace(it) }
    }

    override suspend fun updateStatus(id: String, newStatus: InvitationStatus, reason: String): Result<Invitation> = runCatchingCancellable {
        val path = when (newStatus) {
            InvitationStatus.BLOCKED -> "api/v1/invitations/${id}/block"
            InvitationStatus.ACTIVE,
            InvitationStatus.PARTIALLY_USED,
            InvitationStatus.USED -> "api/v1/invitations/${id}/unblock"
            InvitationStatus.CANCELLED -> "api/v1/invitations/${id}/cancel"
        }
        val body = StatusReasonRequestDto(reason)
        client.post<InvitationDto>(path, body).toDomainInvitation().also { replace(it) }
    }

    override suspend fun getInvitationsByTable(tableId: String): Result<List<Invitation>> =
        searchInvitations("").map { list -> list.filter { it.tableId == tableId } }

    override suspend fun recordAdmission(invitationId: String, count: Int): Result<Invitation> =
        Result.failure(UnsupportedOperationException("Les admissions sont réalisées par CheckInRepository."))

    override suspend fun reverseAdmission(invitationId: String, count: Int): Result<Invitation> =
        Result.failure(UnsupportedOperationException("Les reverse sont réalisés par CheckInRepository."))

    override suspend fun resetDemoData(): Result<Unit> =
        Result.failure(UnsupportedOperationException("Les données de démonstration sont désactivées."))

    override suspend fun clearCachedData() {
        invitations.value = emptyList()
    }

    private fun replace(invitation: Invitation) {
        invitations.value = invitations.value.filterNot { it.id == invitation.id } + invitation
    }

    private suspend fun fetchAllPages(
        fetch: suspend (page: Int) -> List<InvitationDto>,
    ): List<InvitationDto> {
        val result = mutableListOf<InvitationDto>()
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
}
