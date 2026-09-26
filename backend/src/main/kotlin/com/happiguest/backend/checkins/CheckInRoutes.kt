package com.happiguest.backend.checkins

import com.happiguest.backend.common.Role
import com.happiguest.backend.common.canonicalIdempotencyKey
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import com.happiguest.backend.common.requireRole
import com.happiguest.backend.common.resolveOperationalEventId
import com.happiguest.backend.database.DatabaseFactory
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import java.util.UUID

fun Route.checkInRoutes(
    service: CheckInService,
    database: DatabaseFactory,
    legacyEventId: UUID? = null,
) = authenticate("auth-jwt") {
    route("/api/v1/check-ins") {
        get {
            val (actor, role) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            call.respond(
                service.history(
                    parseUuidOrThrow(actor, "actor"),
                    role,
                    call.request.queryParameters["page"]?.toIntOrNull() ?: 0,
                    call.request.queryParameters["size"]?.toIntOrNull() ?: 50,
                    eventId,
                ),
            )
        }
        post {
            val (actor, _) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            val body = call.receive<CheckInRequest>()
            val key = canonicalIdempotencyKey(call.request.headers["Idempotency-Key"], body.clientRequestId)
            call.respond(service.checkIn(body.copy(clientRequestId = body.clientRequestId ?: key), parseUuidOrThrow(actor, "actor"), call.requestId(), eventId))
        }
        post("/{id}/reverse") {
            val (actor, _) = call.requireRole(database, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            service.reverse(
                parseUuidOrThrow(call.parameters["id"], "id"),
                call.receive<ReverseRequest>().reason,
                parseUuidOrThrow(actor, "actor"),
                call.requestId(),
                eventId,
            )
            call.respond(mapOf("reversed" to true))
        }
    }
    route("/api/v1/access-refusals") {
        post {
            val (actor, _) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            val body = call.receive<RefusalRequest>()
            val key = canonicalIdempotencyKey(call.request.headers["Idempotency-Key"], body.clientRequestId)
            call.respond(service.refusal(body.copy(clientRequestId = body.clientRequestId ?: key), parseUuidOrThrow(actor, "actor"), call.requestId(), eventId))
        }
    }
}
