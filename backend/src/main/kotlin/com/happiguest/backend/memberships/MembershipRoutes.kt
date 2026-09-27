package com.happiguest.backend.memberships

import com.happiguest.backend.common.Pagination
import com.happiguest.backend.common.currentUser
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.respondPaginationHeaders
import com.happiguest.backend.database.DatabaseFactory
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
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
    }
    route("/api/v1/events/{eventId}/user-directory") {
        get {
            val pagination = Pagination.from(call.request.queryParameters["page"], call.request.queryParameters["size"])
            val result =
                service.listUserDirectory(
                    parseUuidOrThrow(call.parameters["eventId"], "eventId"),
                    call.currentUser(database),
                    call.request.queryParameters["query"],
                    pagination.page,
                    pagination.size,
                )
            call.respondPaginationHeaders(pagination, result.size)
            call.respond(result)
        }
    }
}
