package com.happiguest.backend.invitations

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.common.Role
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requireEventPermission
import com.happiguest.backend.common.requireRole
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.memberships.EventPermission
import com.happiguest.backend.unifiedqr.UnifiedQrService
import io.ktor.http.HttpHeaders
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.request.receiveText
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

private const val MAX_CSV_BYTES = 2 * 1024 * 1024

fun Route.invitationImportRoutes(
    database: DatabaseFactory,
    unifiedQrService: UnifiedQrService,
) = authenticate("auth-jwt") {
    route("/api/v1/events/{eventId}/invitations/import") {
        post("/preview") {
            call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            val contentLength = call.request.headers[HttpHeaders.ContentLength]?.toLongOrNull()
            if (contentLength != null && contentLength > MAX_CSV_BYTES) {
                throw ApiException(413, ErrorCode.VALIDATION_ERROR, "Le fichier CSV dépasse la taille maximale de 2 Mo.")
            }
            call.respond(InvitationCsvParser.preview(call.receiveText()))
        }
        post("/commit") {
            val (actor, _) = call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            val eventId = parseUuidOrThrow(call.parameters["eventId"], "eventId")
            call.requireEventPermission(database, EventPermission.MANAGE_EVENT, eventId)
            call.respond(
                InvitationImportService(
                    database,
                    unifiedQrService,
                    com.happiguest.backend.commerce
                        .CommerceService(database),
                ).commit(eventId, parseUuidOrThrow(actor, "actor"), call.request.headers["X-Request-ID"] ?: "import", call.receive()),
            )
        }
    }
}
