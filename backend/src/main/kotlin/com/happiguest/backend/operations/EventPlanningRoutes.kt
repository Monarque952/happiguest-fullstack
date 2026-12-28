package com.happiguest.backend.operations

import com.happiguest.backend.common.currentUser
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import com.happiguest.backend.database.DatabaseFactory
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post

fun Route.eventPlanningRoutes(
    service: EventPlanningService,
    database: DatabaseFactory,
) = authenticate("auth-jwt") {
    get("/api/v1/organizations/{organizationId}/venues") {
        call.respond(service.listVenues(parseUuidOrThrow(call.parameters["organizationId"], "organizationId"), call.currentUser(database)))
    }
    post("/api/v1/organizations/{organizationId}/venues") {
        call.respond(service.createVenue(parseUuidOrThrow(call.parameters["organizationId"], "organizationId"), call.receive(), call.currentUser(database), call.requestId()))
    }
    patch("/api/v1/organizations/{organizationId}/venues/{venueId}") {
        call.respond(service.updateVenue(parseUuidOrThrow(call.parameters["organizationId"], "organizationId"), parseUuidOrThrow(call.parameters["venueId"], "venueId"), call.receive(), call.currentUser(database), call.requestId()))
    }
    delete("/api/v1/organizations/{organizationId}/venues/{venueId}") {
        service.deleteVenue(parseUuidOrThrow(call.parameters["organizationId"], "organizationId"), parseUuidOrThrow(call.parameters["venueId"], "venueId"), call.currentUser(database), call.requestId())
        call.respond(mapOf("status" to "deleted"))
    }
    get("/api/v1/events/{eventId}/sessions") {
        call.respond(service.listSessions(parseUuidOrThrow(call.parameters["eventId"], "eventId"), call.currentUser(database)))
    }
    post("/api/v1/events/{eventId}/sessions") {
        call.respond(service.createSession(parseUuidOrThrow(call.parameters["eventId"], "eventId"), call.receive(), call.currentUser(database), call.requestId()))
    }
    patch("/api/v1/events/{eventId}/sessions/{sessionId}") {
        call.respond(service.updateSession(parseUuidOrThrow(call.parameters["eventId"], "eventId"), parseUuidOrThrow(call.parameters["sessionId"], "sessionId"), call.receive(), call.currentUser(database), call.requestId()))
    }
    post("/api/v1/events/{eventId}/sessions/{sessionId}/cancel") {
        call.respond(service.changeSessionStatus(parseUuidOrThrow(call.parameters["eventId"], "eventId"), parseUuidOrThrow(call.parameters["sessionId"], "sessionId"), true, call.currentUser(database), call.requestId()))
    }
    post("/api/v1/events/{eventId}/sessions/{sessionId}/restore") {
        call.respond(service.changeSessionStatus(parseUuidOrThrow(call.parameters["eventId"], "eventId"), parseUuidOrThrow(call.parameters["sessionId"], "sessionId"), false, call.currentUser(database), call.requestId()))
    }
    get("/api/v1/organizations/{organizationId}/delegations") {
        call.respond(service.listDelegations(parseUuidOrThrow(call.parameters["organizationId"], "organizationId"), call.currentUser(database)))
    }
    post("/api/v1/organizations/{organizationId}/delegations") {
        call.respond(service.createDelegation(parseUuidOrThrow(call.parameters["organizationId"], "organizationId"), call.receive(), call.currentUser(database), call.requestId()))
    }
    post("/api/v1/delegations/{delegationId}/accept") {
        call.respond(service.acceptDelegation(parseUuidOrThrow(call.parameters["delegationId"], "delegationId"), call.currentUser(database), call.requestId()))
    }
    post("/api/v1/delegations/{delegationId}/revoke") {
        call.respond(service.revokeDelegation(parseUuidOrThrow(call.parameters["delegationId"], "delegationId"), call.currentUser(database), call.requestId()))
    }
}
