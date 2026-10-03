package com.happiguest.backend.users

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

fun Route.userRoutes(
    service: UserService,
    database: DatabaseFactory,
) = authenticate("auth-jwt") {
    route("/api/v1/users") {
        get {
            call.requireRole(database, Role.ADMIN)
            call.respond(service.list())
        }
        post {
            val (actor, _) = call.requireRole(database, Role.ADMIN)
            call.respond(service.create(call.receive(), parseUuidOrThrow(actor, "actor"), call.requestId()))
        }
        get("/{id}") {
            call.requireRole(database, Role.ADMIN)
            call.respond(service.get(parseUuidOrThrow(call.parameters["id"], "id")))
        }
        patch("/{id}") {
            val (actor, _) = call.requireRole(database, Role.ADMIN)
            call.respond(
                service.update(parseUuidOrThrow(call.parameters["id"], "id"), call.receive(), parseUuidOrThrow(actor, "actor"), call.requestId()),
            )
        }
        post("/{id}/disable") {
            val (actor, _) = call.requireRole(database, Role.ADMIN)
            call.respond(service.setActive(parseUuidOrThrow(call.parameters["id"], "id"), false, parseUuidOrThrow(actor, "actor"), call.requestId()))
        }
        post("/{id}/enable") {
            val (actor, _) = call.requireRole(database, Role.ADMIN)
            call.respond(service.setActive(parseUuidOrThrow(call.parameters["id"], "id"), true, parseUuidOrThrow(actor, "actor"), call.requestId()))
        }
        post("/{id}/reset-password") {
            val (actor, _) = call.requireRole(database, Role.ADMIN)
            call.respond(
                service.resetPassword(
                    parseUuidOrThrow(call.parameters["id"], "id"),
                    call.receive<ResetPasswordRequest>().password,
                    parseUuidOrThrow(actor, "actor"),
                    call.requestId(),
                ),
            )
        }
    }
}
