package com.happiguest.backend.auth

import com.happiguest.backend.common.requestId
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import java.util.UUID

fun Route.authRoutes(service: AuthService) {
    route("/api/v1/auth") {
        post("/login") {
            val body = call.receive<LoginRequest>()
            call.respond(service.login(body.username, body.password, body.deviceId, call.requestId()))
        }
        post("/refresh") {
            val body = call.receive<RefreshRequest>()
            call.respond(service.refresh(body.refreshToken))
        }
        post("/logout") {
            val body = call.receive<LogoutRequest>()
            service.logout(body.refreshToken, call.requestId())
            call.respond(HttpStatusCode.NoContent)
        }
        authenticate("auth-jwt") {
            get("/me") {
                val principal = call.principal<JWTPrincipal>() ?: error("Missing principal")
                val user =
                    service.findUserById(UUID.fromString(principal.payload.subject))
                        ?: io.ktor.server.plugins
                            .NotFoundException()
                call.respond(user)
            }
        }
    }
}
