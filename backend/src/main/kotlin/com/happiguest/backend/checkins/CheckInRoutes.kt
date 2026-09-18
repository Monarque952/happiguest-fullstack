package com.happiguest.backend.checkins

import com.happiguest.backend.common.Role
import com.happiguest.backend.common.requestId
import com.happiguest.backend.common.requireRole
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import java.util.UUID

fun Route.checkInRoutes(service: CheckInService) =
    authenticate("auth-jwt") {
        route("/api/v1/check-ins") {
            get {
                call.requireRole(Role.SUPERVISOR, Role.ADMIN)
                call.respond(
                    service.history(
                        call.request.queryParameters["page"]?.toIntOrNull() ?: 0,
                        call.request.queryParameters["size"]?.toIntOrNull() ?: 50,
                    ),
                )
            }
            post {
                val (actor, _) = call.requireRole(Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
                val body = call.receive<CheckInRequest>()
                val key = call.request.headers["Idempotency-Key"]
                call.respond(service.checkIn(body.copy(clientRequestId = body.clientRequestId ?: key), UUID.fromString(actor), call.requestId()))
            }
            post("/{id}/reverse") {
                val (actor, _) = call.requireRole(Role.SUPERVISOR, Role.ADMIN)
                service.reverse(
                    UUID.fromString(call.parameters["id"]),
                    call.receive<ReverseRequest>().reason,
                    UUID.fromString(actor),
                    call.requestId(),
                )
                call.respond(mapOf("reversed" to true))
            }
        }
        route("/api/v1/access-refusals") {
            post {
                val (actor, _) = call.requireRole(Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
                val body = call.receive<RefusalRequest>()
                val key = call.request.headers["Idempotency-Key"]
                call.respond(service.refusal(body.copy(clientRequestId = body.clientRequestId ?: key), UUID.fromString(actor), call.requestId()))
            }
        }
    }
