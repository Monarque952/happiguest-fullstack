package com.happiguest.backend.common

import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.memberships.EventMembership
import com.happiguest.backend.memberships.JdbcMembershipService
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.header
import java.util.UUID

data class EventContext(
    val eventId: UUID,
    val organizationId: UUID,
    val membership: EventMembership,
)

fun ApplicationCall.requireEventContext(
    database: DatabaseFactory,
    eventId: UUID? = null,
): EventContext {
    val user = currentUser(database)
    val rawEventId = eventId?.toString() ?: request.header("X-Event-ID")
    val selectedEventId =
        parseUuidOrThrow(rawEventId, "eventId")
    val membership = JdbcMembershipService(database).requireActive(user.id, selectedEventId)
    return EventContext(
        eventId = selectedEventId,
        organizationId = UUID.fromString(membership.organizationId),
        membership = membership,
    )
}

fun ApplicationCall.resolveOperationalEventId(
    database: DatabaseFactory,
    fallbackEventId: UUID? = null,
): UUID? {
    val selected = request.header("X-Event-ID")?.let { parseUuidOrThrow(it, "X-Event-ID") } ?: fallbackEventId
    if (selected != null) requireEventContext(database, selected)
    return selected
}
