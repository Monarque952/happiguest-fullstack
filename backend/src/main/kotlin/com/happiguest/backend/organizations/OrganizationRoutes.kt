package com.happiguest.backend.organizations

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

fun Route.organizationRoutes(
    service: OrganizationService,
    eventService: com.happiguest.backend.events.EventService,
    database: DatabaseFactory,
) = authenticate("auth-jwt") {
    route("/api/v1/organizations") {
        get {
            call.respond(service.list(call.currentUser(database)))
        }
        post {
            val actor = call.currentUser(database)
            val body = call.receive<CreateOrganizationRequest>()
            call.respond(service.create(body.name, body.slug, actor))
        }
        get("/{organizationId}") {
            val actor = call.currentUser(database)
            call.respond(service.get(parseUuidOrThrow(call.parameters["organizationId"], "organizationId"), actor))
        }
        patch("/{organizationId}") {
            call.respond(
                service.update(
                    parseUuidOrThrow(call.parameters["organizationId"], "organizationId"),
                    call.receive(),
                    call.currentUser(database),
                    call.requestId(),
                ),
            )
        }
        post("/{organizationId}/archive") {
            call.respond(service.archive(parseUuidOrThrow(call.parameters["organizationId"], "organizationId"), call.currentUser(database), call.requestId()))
        }
        post("/{organizationId}/restore") {
            call.respond(service.restore(parseUuidOrThrow(call.parameters["organizationId"], "organizationId"), call.currentUser(database), call.requestId()))
        }
        get("/{organizationId}/events") {
            call.respond(
                eventService.listForOrganization(
                    parseUuidOrThrow(call.parameters["organizationId"], "organizationId"),
                    call.currentUser(database),
                ),
            )
        }
        post("/{organizationId}/events") {
            val actor = call.currentUser(database)
            val body = call.receive<com.happiguest.backend.events.CreateEventRequest>()
            call.respond(
                eventService.create(
                    parseUuidOrThrow(call.parameters["organizationId"], "organizationId"),
                    body,
                    actor,
                ),
            )
        }
    }
}
