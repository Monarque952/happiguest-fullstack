package com.happiguest.backend.tables

import com.happiguest.backend.common.Role
import com.happiguest.backend.common.requestId
import com.happiguest.backend.common.requireRole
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

fun Route.tableRoutes(service: TableService) =
    authenticate("auth-jwt") {
        route("/api/v1/tables") {
            get {
                call.requireRole(Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
                call.respond(service.list())
            }
            get("/{id}") {
                call.requireRole(Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
                call.respond(
                    service.get(UUID.fromString(call.parameters["id"])) ?: io.ktor.server.plugins
                        .NotFoundException(),
                )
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
            delete("/{id}") {
                val (actor, _) = call.requireRole(Role.ADMIN)
                service.delete(UUID.fromString(call.parameters["id"]), UUID.fromString(actor), call.requestId())
                call.respond(
                    mapOf("deleted" to true),
                )
            }
        }
    }
