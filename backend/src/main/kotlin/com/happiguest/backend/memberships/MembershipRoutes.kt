package com.happiguest.backend.memberships

import com.happiguest.backend.common.currentUser
import com.happiguest.backend.database.DatabaseFactory
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route

fun Route.membershipRoutes(
    service: MembershipService,
    database: DatabaseFactory,
) = authenticate("auth-jwt") {
    route("/api/v1/me/events") {
        get {
            call.respond(service.listForUser(call.currentUser(database).id))
        }
    }
}
