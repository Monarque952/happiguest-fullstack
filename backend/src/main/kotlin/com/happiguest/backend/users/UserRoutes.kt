package com.happiguest.backend.users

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

fun Route.userRoutes(service: UserService) =
    authenticate("auth-jwt") {
        route("/api/v1/users") {
            get {
                call.requireRole(Role.ADMIN)
                call.respond(service.list())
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
            post("/{id}/disable") {
                val (actor, _) = call.requireRole(Role.ADMIN)
                call.respond(service.setActive(UUID.fromString(call.parameters["id"]), false, UUID.fromString(actor), call.requestId()))
            }
            post("/{id}/enable") {
                val (actor, _) = call.requireRole(Role.ADMIN)
                call.respond(service.setActive(UUID.fromString(call.parameters["id"]), true, UUID.fromString(actor), call.requestId()))
            }
            post("/{id}/reset-password") {
                val (actor, _) = call.requireRole(Role.ADMIN)
                call.respond(
                    service.resetPassword(
                        UUID.fromString(call.parameters["id"]),
                        call.receive<ResetPasswordRequest>().password,
                        UUID.fromString(actor),
                        call.requestId(),
                    ),
                )
            }
        }
    }
