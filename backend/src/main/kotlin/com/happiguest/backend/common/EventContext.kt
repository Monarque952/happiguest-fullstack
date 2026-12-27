package com.happiguest.backend.common

import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.events.EventStatus
import com.happiguest.backend.memberships.EventMembership
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.header
import java.util.UUID

data class EventContext(
    val eventId: UUID,
    val organizationId: UUID,
    val membership: EventMembership,
    val eventStatus: EventStatus = EventStatus.ACTIVE,
)

fun ApplicationCall.requireEventContext(
    database: DatabaseFactory,
    eventId: UUID? = null,
): EventContext {
    val user = currentUser(database)
    val rawEventId = eventId?.toString() ?: request.header("X-Event-ID")
    val selectedEventId =
        parseUuidOrThrow(rawEventId, "eventId")
    return AuthorizationService(database).requireEventContext(user, selectedEventId)
}

fun ApplicationCall.resolveOperationalEventId(
    database: DatabaseFactory,
    fallbackEventId: UUID? = null,
): UUID {
    val selected = request.header("X-Event-ID")?.let { parseUuidOrThrow(it, "X-Event-ID") } ?: fallbackEventId
    if (selected == null) throw ApiException(400, ErrorCode.EVENT_CONTEXT_REQUIRED, "Un événement actif doit être sélectionné.")
    requireEventContext(database, selected)
    return selected
}
