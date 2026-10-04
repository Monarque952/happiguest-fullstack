package com.happiguest.backend.checkins

import com.happiguest.backend.common.Pagination
import com.happiguest.backend.common.Role
import com.happiguest.backend.common.canonicalIdempotencyKey
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import com.happiguest.backend.common.requireEventPermission
import com.happiguest.backend.common.requireRole
import com.happiguest.backend.common.resolveOperationalEventId
import com.happiguest.backend.common.respondPaginationHeaders
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.memberships.EventPermission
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
            if (eventId != null) call.requireEventPermission(database, EventPermission.READ, eventId)
            val pagination = Pagination.from(call.request.queryParameters["page"], call.request.queryParameters["size"])
            val result =
                service.history(
                    parseUuidOrThrow(actor, "actor"),
                    role,
                    pagination.page,
                    pagination.size,
                    eventId,
                )
            call.respondPaginationHeaders(pagination, result.size)
            call.respond(result)
        }
        post {
            val (actor, _) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            if (eventId != null) call.requireEventPermission(database, EventPermission.CHECK_IN, eventId)
            val body = call.receive<CheckInRequest>()
            val key = canonicalIdempotencyKey(call.request.headers["Idempotency-Key"], body.clientRequestId)
            call.respond(service.checkIn(body.copy(clientRequestId = body.clientRequestId ?: key), parseUuidOrThrow(actor, "actor"), call.requestId(), eventId))
        }
        post("/{id}/reverse") {
            val (actor, _) = call.requireRole(database, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            if (eventId != null) call.requireEventPermission(database, EventPermission.CHECK_IN, eventId)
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
        get {
            val (actor, role) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            if (eventId != null) call.requireEventPermission(database, EventPermission.READ, eventId)
            val pagination = Pagination.from(call.request.queryParameters["page"], call.request.queryParameters["size"])
            val result = service.refusalHistory(parseUuidOrThrow(actor, "actor"), role, pagination.page, pagination.size, eventId)
            call.respondPaginationHeaders(pagination, result.size)
            call.respond(result)
        }
        post {
            val (actor, _) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = call.resolveOperationalEventId(database, legacyEventId)
            if (eventId != null) call.requireEventPermission(database, EventPermission.CHECK_IN, eventId)
            val body = call.receive<RefusalRequest>()
            val key = canonicalIdempotencyKey(call.request.headers["Idempotency-Key"], body.clientRequestId)
            call.respond(service.refusal(body.copy(clientRequestId = body.clientRequestId ?: key), parseUuidOrThrow(actor, "actor"), call.requestId(), eventId))
        }
    }
}
