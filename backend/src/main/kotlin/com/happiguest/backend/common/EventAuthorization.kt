package com.happiguest.backend.common

import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.memberships.EventPermission
import com.happiguest.backend.memberships.JdbcMembershipService
import io.ktor.server.application.ApplicationCall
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
    if (user.mustChangePassword) {
        throw ApiException(403, ErrorCode.PASSWORD_CHANGE_REQUIRED, "Le changement de mot de passe est obligatoire avant toute autre action.")
    }
    val context = requireEventContext(database, eventId)
    if (user.role != Role.ADMIN) {
        JdbcMembershipService(database).requirePermission(context.membership, permission)
    }
    return context
}
