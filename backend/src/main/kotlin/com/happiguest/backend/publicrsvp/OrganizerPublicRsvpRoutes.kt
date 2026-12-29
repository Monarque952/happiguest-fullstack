package com.happiguest.backend.publicrsvp

import com.happiguest.backend.common.currentUser
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import com.happiguest.backend.common.requireEventPermission
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.memberships.EventPermission
import com.happiguest.backend.unifiedqr.UnifiedQrService
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.organizerPublicRsvpRoutes(
    service: PublicRsvpService,
    database: DatabaseFactory,
    unifiedQrService: UnifiedQrService,
) = authenticate("auth-jwt") {
    route("/api/v1/events/{eventId}") {
        get("/public-settings") {
            val eventId = call.eventId()
            call.requireEventPermission(database, EventPermission.READ, eventId)
            call.respond(service.getSettings(eventId))
        }
        patch("/public-settings") {
            val eventId = call.eventId()
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(service.updateSettings(eventId, call.receive(), call.currentUser(database).id, call.requestId()))
        }
        get("/rsvp-summary") {
            val eventId = call.eventId()
            call.requireEventPermission(database, EventPermission.READ, eventId)
            call.respond(service.summary(eventId))
        }
        route("/invitations/{invitationId}/guest-link") {
            post {
                val eventId = call.eventId()
                val invitationId = parseUuidOrThrow(call.parameters["invitationId"], "invitationId")
                call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
                call.respond(service.createGuestLink(eventId, invitationId, call.currentUser(database).id, call.requestId()))
            }
            post("/revoke") {
                val eventId = call.eventId()
                val invitationId = parseUuidOrThrow(call.parameters["invitationId"], "invitationId")
                call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
                service.revokeGuestLink(eventId, invitationId, call.currentUser(database).id, call.requestId())
                call.respondText("", status = io.ktor.http.HttpStatusCode.NoContent)
            }
        }
        route("/invitations/{invitationId}/unified-credential") {
            post {
                val eventId = call.eventId()
                val invitationId = parseUuidOrThrow(call.parameters["invitationId"], "invitationId")
                call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
                call.respond(unifiedQrService.issue(eventId, invitationId, call.currentUser(database).id, call.requestId()))
            }
            post("/rotate") {
                val eventId = call.eventId()
                val invitationId = parseUuidOrThrow(call.parameters["invitationId"], "invitationId")
                call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
                call.respond(unifiedQrService.issue(eventId, invitationId, call.currentUser(database).id, call.requestId(), rotate = true))
            }
        }
    }
}

private fun io.ktor.server.application.ApplicationCall.eventId() = parseUuidOrThrow(parameters["eventId"], "eventId")
