package com.happiguest.backend.audit

import com.happiguest.backend.common.Pagination
import com.happiguest.backend.common.Role
import com.happiguest.backend.common.requireEventPermission
import com.happiguest.backend.common.requireRole
import com.happiguest.backend.common.resolveOperationalEventId
import com.happiguest.backend.common.respondPaginationHeaders
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.memberships.EventPermission
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route

fun Route.auditRoutes(
    service: AuditService,
    database: DatabaseFactory,
    legacyEventId: java.util.UUID? = null,
) = authenticate("auth-jwt") {
    route("/api/v1/audit") {
        get {
            call.requireRole(database, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            if (eventId != null) call.requireEventPermission(database, EventPermission.AUDIT, eventId)
            val pagination = Pagination.from(call.request.queryParameters["page"], call.request.queryParameters["size"])
            val result =
                service.list(
                    pagination.page,
                    pagination.size,
                    call.request.queryParameters["action"],
                    eventId,
                )
            call.respondPaginationHeaders(pagination, result.size)
            call.respond(result)
        }
    }
}
