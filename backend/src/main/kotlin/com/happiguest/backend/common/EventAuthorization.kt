package com.happiguest.backend.common

import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.memberships.EventPermission
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.header
import java.util.UUID

/**
 * Authorizes mutations against the active event membership rather than relying
 * only on the user's global role. Global ADMIN remains a compatible bypass.
 */
fun ApplicationCall.requireEventPermission(
    database: DatabaseFactory,
    permission: EventPermission,
    eventId: UUID? = null,
): EventContext {
    val user = currentUser(database)
    val selectedEventId =
        eventId ?: request.header("X-Event-ID")?.let { parseUuidOrThrow(it, "X-Event-ID") }
            ?: throw ApiException(400, ErrorCode.EVENT_CONTEXT_REQUIRED, "Un événement actif doit être sélectionné.")
    return AuthorizationService(database).requireEventPermission(user, selectedEventId, permission)
}
