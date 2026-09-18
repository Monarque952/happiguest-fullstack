package com.happiguest.backend.invitations

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.common.Role
import com.happiguest.backend.common.requestId
import com.happiguest.backend.common.requireRole
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import java.util.UUID

fun Route.invitationRoutes(service: InvitationService) =
    authenticate("auth-jwt") {
        route("/api/v1/invitations") {
            get {
                call.requireRole(Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
                val query = call.request.queryParameters["query"] ?: ""
                val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 0
                val size = call.request.queryParameters["size"]?.toIntOrNull() ?: 50
                call.respond(service.search(query, page, size))
            }
            get("/{id}") {
                call.requireRole(Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
                val id = UUID.fromString(call.parameters["id"])
                call.respond(
                    service.get(id) ?: io.ktor.server.plugins
                        .NotFoundException(),
                )
            }
            post("/resolve") {
                val (actor, _) = call.requireRole(Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
                val resolved = service.resolve(call.receive<ResolveQrRequest>().qrValue, UUID.fromString(actor), call.requestId())
                call.respond(resolved ?: throw ApiException(404, ErrorCode.UNKNOWN_INVITATION, "QR inconnu."))
            }
            post {
                val (actor, _) = call.requireRole(Role.ADMIN)
                call.respond(service.create(call.receive(), UUID.fromString(actor), call.requestId()))
            }
            patch("/{id}") {
                val (actor, _) = call.requireRole(Role.ADMIN)
                call.respond(
                    service.update(UUID.fromString(call.parameters["id"]), call.receive(), UUID.fromString(actor), call.requestId()),
                )
            }
            post("/{id}/block") {
                val (actor, _) = call.requireRole(Role.SUPERVISOR, Role.ADMIN)
                call.respond(
                    service.changeStatus(UUID.fromString(call.parameters["id"]), "BLOCKED", null, UUID.fromString(actor), call.requestId()),
                )
            }
            post("/{id}/unblock") {
                val (actor, _) = call.requireRole(Role.SUPERVISOR, Role.ADMIN)
                call.respond(
                    service.changeStatus(UUID.fromString(call.parameters["id"]), "ACTIVE", null, UUID.fromString(actor), call.requestId()),
                )
            }
            post("/{id}/cancel") {
                val (actor, _) = call.requireRole(Role.ADMIN)
                call.respond(
                    service.changeStatus(
                        UUID.fromString(call.parameters["id"]),
                        "CANCELLED",
                        call.receive<StatusReasonRequest>().reason,
                        UUID.fromString(actor),
                        call.requestId(),
                    ),
                )
            }
        }
    }
