package com.happiguest.backend.auth

import com.happiguest.backend.common.currentUser
import com.happiguest.backend.common.requestId
import com.happiguest.backend.database.DatabaseFactory
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.authRoutes(
    service: AuthService,
    database: DatabaseFactory,
) {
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
            post("/change-password") {
                val user = call.currentUser(database)
                val body = call.receive<ChangePasswordRequest>()
                call.respond(
                    service.changePassword(
                        user.id,
                        body.currentPassword,
                        body.newPassword,
                        call.requestId(),
                    ),
                )
            }
            get("/me") {
                val user = call.currentUser(database)
                call.respond(PublicUser(user.id.toString(), user.username, user.displayName, user.role.name, true, user.mustChangePassword))
            }
        }
    }
}
