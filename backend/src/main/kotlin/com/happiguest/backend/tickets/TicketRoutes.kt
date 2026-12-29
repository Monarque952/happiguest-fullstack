package com.happiguest.backend.tickets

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
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.ticketRoutes(
    service: TicketService,
    database: DatabaseFactory,
) = authenticate("auth-jwt") {
    route("/api/v1/events/{eventId}/tickets") {
        get("/categories") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.READ, eventId)
            call.respond(service.categories(eventId))
        }
        post("/categories") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            val context = call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(service.createCategory(eventId, context.organizationId, call.receive(), call.currentUser(database).id, call.requestId()))
        }
        get("/orders") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.READ, eventId)
            call.respond(service.orders(eventId))
        }
        post("/orders") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            val context = call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(service.createOrder(eventId, context.organizationId, call.receive(), call.currentUser(database).id, call.requestId()))
        }
        delete("/orders/{orderId}") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            service.cancelOrder(eventId, parseUuidOrThrow(call.parameters["orderId"], "orderId"), call.currentUser(database).id, call.requestId())
            call.respond(
                mapOf("cancelled" to true),
            )
        }
        post("/{ticketId}/transfer") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(
                service.transferTicket(
                    eventId,
                    parseUuidOrThrow(call.parameters["ticketId"], "ticketId"),
                    call.receive(),
                    call.currentUser(database).id,
                    call.requestId(),
                ),
            )
        }
    }
}
