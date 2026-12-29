package com.happiguest.backend.access

import com.happiguest.backend.checkins.CheckInRequest
import com.happiguest.backend.checkins.CheckInService
import com.happiguest.backend.common.Role
import com.happiguest.backend.common.currentUser
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import com.happiguest.backend.common.requireEventPermission
import com.happiguest.backend.common.requireRole
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.memberships.EventPermission
import com.happiguest.backend.tickets.TicketCheckInService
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

fun Route.accessRoutes(
    service: AccessControlService,
    checkInService: CheckInService,
    ticketCheckInService: TicketCheckInService,
    database: DatabaseFactory,
) = authenticate("auth-jwt") {
    route("/api/v1/events/{eventId}/access") {
        get("/zones") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.READ, eventId)
            call.respond(service.listZones(eventId))
        }
        post("/zones") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            val user = call.currentUser(database)
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(service.createZone(eventId, call.receive<CreateAccessZoneRequest>().name, user.id, call.requestId()))
        }
        post("/zones/{zoneId}/gates") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            val user = call.currentUser(database)
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(service.createGate(eventId, parseUuidOrThrow(call.parameters["zoneId"], "zoneId"), call.receive<CreateAccessGateRequest>().name, user.id, call.requestId()))
        }
        patch("/zones/{zoneId}") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            val user = call.currentUser(database)
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(service.updateZone(eventId, parseUuidOrThrow(call.parameters["zoneId"], "zoneId"), call.receive(), user.id, call.requestId()))
        }
        delete("/zones/{zoneId}") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            val user = call.currentUser(database)
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            service.deleteZone(eventId, parseUuidOrThrow(call.parameters["zoneId"], "zoneId"), user.id, call.requestId())
            call.respond(mapOf("deleted" to true))
        }
        patch("/zones/{zoneId}/gates/{gateId}") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            val user = call.currentUser(database)
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(service.updateGate(eventId, parseUuidOrThrow(call.parameters["zoneId"], "zoneId"), parseUuidOrThrow(call.parameters["gateId"], "gateId"), call.receive(), user.id, call.requestId()))
        }
        delete("/zones/{zoneId}/gates/{gateId}") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            val user = call.currentUser(database)
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            service.deleteGate(eventId, parseUuidOrThrow(call.parameters["zoneId"], "zoneId"), parseUuidOrThrow(call.parameters["gateId"], "gateId"), user.id, call.requestId())
            call.respond(mapOf("deleted" to true))
        }
        post("/invitations/{invitationId}/sessions") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            val user = call.currentUser(database)
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            service.assignSession(eventId, parseUuidOrThrow(call.parameters["invitationId"], "invitationId"), parseUuidOrThrow(call.receive<AssignAccessSessionRequest>().sessionId, "sessionId"), user.id, call.requestId())
            call.respond(mapOf("assigned" to true))
        }
        post("/resolve-qr") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.CHECK_IN, eventId)
            call.respond(service.resolve(eventId, call.receive()))
        }
        post("/check-in") {
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            val (actor, _) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            call.requireEventPermission(database, EventPermission.CHECK_IN, eventId)
            val body = call.receive<AccessCheckInRequest>()
            val resolved = service.resolve(eventId, AccessResolveRequest(body.qrContent, body.sessionId, body.gateId))
            if (resolved.decision != "ADMIT") {
                call.respond(resolved)
            } else if (resolved.ticketId != null) {
                call.respond(ticketCheckInService.checkIn(eventId, UUID.fromString(resolved.ticketId), UUID.fromString(actor), body.sessionId, body.gateId, body.deviceId, body.clientRequestId, call.requestId()))
            } else if (resolved.invitationId == null) {
                call.respond(resolved)
            } else {
                call.respond(checkInService.checkIn(CheckInRequest(resolved.invitationId, body.persons, body.deviceId, body.clientRequestId, body.sessionId, body.gateId, body.qrContent), UUID.fromString(actor), call.requestId(), eventId))
            }
        }
    }
}
