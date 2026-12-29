package com.happiguest.backend.operations

import com.happiguest.backend.common.currentUser
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import com.happiguest.backend.common.requireEventPermission
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.memberships.EventPermission
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.p5OperationsRoutes(
    service: P5OperationsService,
    database: DatabaseFactory,
) = authenticate("auth-jwt") {
    route("/api/v1/events/{eventId}/operations") {
        post("/tasks") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            val context = call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(service.createTask(eventId, context.organizationId, call.currentUser(database).id, call.receive(), call.requestId()))
        }
        get("/tasks") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.READ, eventId)
            call.respond(service.tasks(eventId))
        }
        patch("/tasks/{taskId}") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(service.updateTask(eventId, parseUuidOrThrow(call.parameters["taskId"], "taskId"), call.currentUser(database).id, call.receive(), call.requestId()))
        }
        post("/providers") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            val context = call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(service.createProvider(eventId, context.organizationId, call.currentUser(database).id, call.receive(), call.requestId()))
        }
        get("/providers") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.READ, eventId)
            call.respond(service.providers(eventId))
        }
        post("/resources") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            val context = call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(service.createResource(eventId, context.organizationId, call.currentUser(database).id, call.receive(), call.requestId()))
        }
        get("/resources") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.READ, eventId)
            call.respond(service.resources(eventId))
        }
        post("/reservations") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(service.reserveResource(eventId, call.currentUser(database).id, call.receive(), call.requestId()))
        }
        get("/reservations") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.READ, eventId)
            call.respond(service.reservations(eventId))
        }
        get("/summary") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.READ, eventId)
            call.respond(service.summary(eventId))
        }
    }
}
