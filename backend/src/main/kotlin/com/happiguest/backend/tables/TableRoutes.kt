package com.happiguest.backend.tables

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.common.Role
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import com.happiguest.backend.common.requireEventPermission
import com.happiguest.backend.common.requireRole
import com.happiguest.backend.common.resolveOperationalEventId
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.memberships.EventPermission
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import java.util.UUID

fun Route.tableRoutes(
    service: TableService,
    database: DatabaseFactory,
    legacyEventId: UUID? = null,
) = authenticate("auth-jwt") {
    route("/api/v1/tables") {
        get {
            call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            call.respond(service.list(call.resolveOperationalEventId(database, legacyEventId)))
        }
        get("/{id}") {
            call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            call.respond(
                service.get(parseUuidOrThrow(call.parameters["id"], "id"), eventId) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Table introuvable."),
            )
        }
        post {
            val (actor, role) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            if (eventId == null && role != Role.ADMIN) throw ApiException(403, ErrorCode.FORBIDDEN, "Une sélection d'événement est requise.")
            if (eventId != null) call.requireEventPermission(database, EventPermission.MANAGE_EVENT)
            call.respond(service.create(call.receive(), parseUuidOrThrow(actor, "actor"), call.requestId(), eventId))
        }
        patch("/{id}") {
            val (actor, role) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            if (eventId == null && role != Role.ADMIN) throw ApiException(403, ErrorCode.FORBIDDEN, "Une sélection d'événement est requise.")
            if (eventId != null) call.requireEventPermission(database, EventPermission.MANAGE_EVENT)
            call.respond(
                service.update(parseUuidOrThrow(call.parameters["id"], "id"), call.receive(), parseUuidOrThrow(actor, "actor"), call.requestId(), eventId),
            )
        }
        delete("/{id}") {
            val (actor, role) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            if (eventId == null && role != Role.ADMIN) throw ApiException(403, ErrorCode.FORBIDDEN, "Une sélection d'événement est requise.")
            if (eventId != null) call.requireEventPermission(database, EventPermission.MANAGE_EVENT)
            service.delete(parseUuidOrThrow(call.parameters["id"], "id"), parseUuidOrThrow(actor, "actor"), call.requestId(), eventId)
            call.respond(
                mapOf("deleted" to true),
            )
        }
    }
}
