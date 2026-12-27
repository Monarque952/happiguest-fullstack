package com.happiguest.backend.events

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

fun Route.eventRoutes(
    service: JdbcEventService,
    database: DatabaseFactory,
) = authenticate("auth-jwt") {
    route("/api/v1/events/{eventId}") {
        get {
            call.respond(service.get(parseUuidOrThrow(call.parameters["eventId"], "eventId"), call.currentUser(database)))
        }
        patch {
            call.respond(
                service.update(
                    parseUuidOrThrow(call.parameters["eventId"], "eventId"),
                    call.receive(),
                    call.currentUser(database),
                    call.requestId(),
                ),
            )
        }
        post("/archive") {
            call.respond(service.archive(parseUuidOrThrow(call.parameters["eventId"], "eventId"), call.currentUser(database), call.requestId()))
        }
        post("/publish") {
            call.respond(service.publish(parseUuidOrThrow(call.parameters["eventId"], "eventId"), call.currentUser(database), call.requestId()))
        }
        post("/restore") {
            call.respond(service.restore(parseUuidOrThrow(call.parameters["eventId"], "eventId"), call.currentUser(database), call.requestId()))
        }
    }
}
