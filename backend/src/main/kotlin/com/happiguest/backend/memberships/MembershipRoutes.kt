package com.happiguest.backend.memberships

import com.happiguest.backend.common.currentUser
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import com.happiguest.backend.database.DatabaseFactory
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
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
    route("/api/v1/events/{eventId}/memberships") {
        get {
            call.respond(
                service.listForEvent(
                    parseUuidOrThrow(call.parameters["eventId"], "eventId"),
                    call.currentUser(database),
                ),
            )
        }
        post {
            val body = call.receive<CreateEventMembershipRequest>()
            call.respond(
                service.create(
                    parseUuidOrThrow(call.parameters["eventId"], "eventId"),
                    parseUuidOrThrow(body.userId, "userId"),
                    body.role,
                    body.expiresAt,
                    call.currentUser(database),
                    call.requestId(),
                ),
            )
        }
        post("/{membershipId}/revoke") {
            call.respond(
                service.revoke(
                    parseUuidOrThrow(call.parameters["eventId"], "eventId"),
                    parseUuidOrThrow(call.parameters["membershipId"], "membershipId"),
                    call.currentUser(database),
                ),
            )
        }
        patch("/{membershipId}") {
            call.respond(
                service.update(
                    parseUuidOrThrow(call.parameters["eventId"], "eventId"),
                    parseUuidOrThrow(call.parameters["membershipId"], "membershipId"),
                    call.receive(),
                    call.currentUser(database),
                    call.requestId(),
                ),
            )
        }
        post("/{membershipId}/restore") {
            call.respond(
                service.restore(
                    parseUuidOrThrow(call.parameters["eventId"], "eventId"),
                    parseUuidOrThrow(call.parameters["membershipId"], "membershipId"),
                    call.currentUser(database),
                    call.requestId(),
                ),
            )
        }
    }
}
