package com.happiguest.backend.invitations

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.common.Pagination
import com.happiguest.backend.common.Role
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import com.happiguest.backend.common.requireEventPermission
import com.happiguest.backend.common.requireRole
import com.happiguest.backend.common.resolveOperationalEventId
import com.happiguest.backend.common.respondPaginationHeaders
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.memberships.EventPermission
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import java.util.UUID

fun Route.invitationRoutes(
    service: InvitationService,
    database: DatabaseFactory,
    legacyEventId: UUID? = null,
) = authenticate("auth-jwt") {
    route("/api/v1/invitations") {
        get {
            val (_, role) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            val query = call.request.queryParameters["query"] ?: ""
            val pagination = Pagination.from(call.request.queryParameters["page"], call.request.queryParameters["size"])
            val result = service.search(query, pagination.page, pagination.size, role, eventId)
            call.respondPaginationHeaders(pagination, result.size)
            call.respond(result)
        }
        get("/{id}") {
            val (_, role) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            val id = parseUuidOrThrow(call.parameters["id"], "id")
            call.respond(
                service.get(id, role, eventId) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Invitation introuvable."),
            )
        }
        post("/resolve") {
            val (actor, role) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            val resolved = service.resolve(call.receive<ResolveQrRequest>().qrValue, parseUuidOrThrow(actor, "actor"), call.requestId(), role, eventId)
            call.respond(resolved ?: throw ApiException(404, ErrorCode.UNKNOWN_INVITATION, "QR inconnu."))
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
        post("/{id}/block") {
            val (actor, role) = call.requireRole(database, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            call.respond(
                service.changeStatus(parseUuidOrThrow(call.parameters["id"], "id"), "BLOCKED", call.receive<StatusReasonRequest>().reason, parseUuidOrThrow(actor, "actor"), call.requestId(), role, eventId),
            )
        }
        post("/{id}/unblock") {
            val (actor, role) = call.requireRole(database, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            call.respond(
                service.changeStatus(parseUuidOrThrow(call.parameters["id"], "id"), "UNBLOCK", call.receive<StatusReasonRequest>().reason, parseUuidOrThrow(actor, "actor"), call.requestId(), role, eventId),
            )
        }
        post("/{id}/cancel") {
            val (actor, role) = call.requireRole(database, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            call.respond(
                service.changeStatus(
                    parseUuidOrThrow(call.parameters["id"], "id"),
                    "CANCEL",
                    call.receive<StatusReasonRequest>().reason,
                    parseUuidOrThrow(actor, "actor"),
                    call.requestId(),
                    role,
                    eventId,
                ),
            )
        }
    }
}
