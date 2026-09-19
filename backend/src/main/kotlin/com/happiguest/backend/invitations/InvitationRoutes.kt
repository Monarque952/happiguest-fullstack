package com.happiguest.backend.invitations

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.common.Role
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import com.happiguest.backend.common.requireRole
import com.happiguest.backend.database.DatabaseFactory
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
) = authenticate("auth-jwt") {
    route("/api/v1/invitations") {
        get {
            val (_, role) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val query = call.request.queryParameters["query"] ?: ""
            val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 0
            val size = call.request.queryParameters["size"]?.toIntOrNull() ?: 50
            call.respond(service.search(query, page, size, role))
        }
        get("/{id}") {
            val (_, role) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val id = parseUuidOrThrow(call.parameters["id"], "id")
            call.respond(
                service.get(id, role) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Invitation introuvable."),
            )
        }
        post("/resolve") {
            val (actor, role) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val resolved = service.resolve(call.receive<ResolveQrRequest>().qrValue, parseUuidOrThrow(actor, "actor"), call.requestId(), role)
            call.respond(resolved ?: throw ApiException(404, ErrorCode.UNKNOWN_INVITATION, "QR inconnu."))
        }
        post {
            val (actor, _) = call.requireRole(database, Role.ADMIN)
            call.respond(service.create(call.receive(), parseUuidOrThrow(actor, "actor"), call.requestId()))
        }
        patch("/{id}") {
            val (actor, _) = call.requireRole(database, Role.ADMIN)
            call.respond(
                service.update(parseUuidOrThrow(call.parameters["id"], "id"), call.receive(), parseUuidOrThrow(actor, "actor"), call.requestId()),
            )
        }
        post("/{id}/block") {
            val (actor, role) = call.requireRole(database, Role.SUPERVISOR, Role.ADMIN)
            call.respond(
                service.changeStatus(parseUuidOrThrow(call.parameters["id"], "id"), "BLOCKED", call.receive<StatusReasonRequest>().reason, parseUuidOrThrow(actor, "actor"), call.requestId(), role),
            )
        }
        post("/{id}/unblock") {
            val (actor, role) = call.requireRole(database, Role.SUPERVISOR, Role.ADMIN)
            call.respond(
                service.changeStatus(parseUuidOrThrow(call.parameters["id"], "id"), "UNBLOCK", call.receive<StatusReasonRequest>().reason, parseUuidOrThrow(actor, "actor"), call.requestId(), role),
            )
        }
        post("/{id}/cancel") {
            val (actor, role) = call.requireRole(database, Role.ADMIN)
            call.respond(
                service.changeStatus(
                    parseUuidOrThrow(call.parameters["id"], "id"),
                    "CANCEL",
                    call.receive<StatusReasonRequest>().reason,
                    parseUuidOrThrow(actor, "actor"),
                    call.requestId(),
                    role,
                ),
            )
        }
    }
}
