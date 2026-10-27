package com.happiguest.data.remote

import com.happiguest.domain.model.EventMembership
import com.happiguest.domain.model.MembershipStatus
import com.happiguest.domain.repository.EventContextRepository
import com.happiguest.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class RemoteEventContextRepository(
    private val client: RemoteHttpClient,
    private val settings: SettingsRepository,
) : EventContextRepository {
    private val memberships = MutableStateFlow<List<EventMembership>>(emptyList())
    private val selectedEventId = MutableStateFlow<String?>(null)

    override fun observeMemberships(): Flow<List<EventMembership>> = memberships.asStateFlow()

    override fun observeSelectedEventId(): Flow<String?> = selectedEventId.asStateFlow()

    override suspend fun refresh(): Result<List<EventMembership>> = runCatchingCancellable {
        val mapped = client.get<List<EventMembershipDto>>("api/v1/me/events").map { it.toDomain() }
        memberships.value = mapped
        val stored = settings.getSelectedEventId()
        val next = mapped.firstOrNull { it.eventId == stored && it.isOperational() }
            ?: mapped.firstOrNull { it.isOperational() }
        val nextId = next?.eventId
        selectedEventId.value = nextId
        settings.setSelectedEventId(nextId)
        client.setEventContext(nextId)
        mapped
    }

    override suspend fun selectEvent(eventId: String): Result<Unit> = runCatchingCancellable {
        val membership = memberships.value.firstOrNull { it.eventId == eventId }
            ?: error("Événement introuvable pour ce compte.")
        check(membership.isOperational()) { "L'accès à cet événement n'est plus opérationnel." }
        selectedEventId.value = membership.eventId
        settings.setSelectedEventId(membership.eventId)
        client.setEventContext(membership.eventId)
    }

    override suspend fun clear() {
        memberships.value = emptyList()
        selectedEventId.value = null
        settings.setSelectedEventId(null)
        client.setEventContext(null)
    }

    private fun EventMembershipDto.toDomain() = EventMembership(
        id = id,
        eventId = eventId,
        eventName = eventName,
        organizationId = organizationId,
        role = role,
        status = MembershipStatus.valueOf(status),
        eventStatus = runCatching { com.happiguest.domain.model.EventStatus.valueOf(eventStatus) }
            .getOrDefault(com.happiguest.domain.model.EventStatus.ACTIVE),
        operational = operational,
        expiresAt = expiresAt,
    )

    private fun EventMembership.isOperational(): Boolean =
        status == MembershipStatus.ACTIVE && eventStatus == com.happiguest.domain.model.EventStatus.ACTIVE && operational
}
