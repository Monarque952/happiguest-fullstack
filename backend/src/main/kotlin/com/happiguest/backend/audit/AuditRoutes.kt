package com.happiguest.backend.audit

import com.happiguest.backend.common.Role
import com.happiguest.backend.common.requireRole
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route

fun Route.auditRoutes(service: AuditService) =
    authenticate("auth-jwt") {
        route("/api/v1/audit") {
            get {
                call.requireRole(Role.SUPERVISOR, Role.ADMIN)
                call.respond(
                    service.list(
                        call.request.queryParameters["page"]?.toIntOrNull() ?: 0,
                        call.request.queryParameters["size"]?.toIntOrNull() ?: 50,
                        call.request.queryParameters["action"],
                    ),
                )
            }
        }
    }
