package com.happiguest.backend.publicrsvp

import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import io.ktor.http.HttpHeaders
import io.ktor.server.request.header
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.publicRsvpRoutes(service: PublicRsvpService) {
    route("/api/v1/public") {
        post("/invitation-links/resolve") {
            // Nginx overwrites X-Real-IP with the actual peer address. The
            // first X-Forwarded-For value is client-controlled and must not be
            // used as an anti-abuse identity.
            val clientKey =
                call.request
                    .header("X-Real-IP")
                    ?.trim()
                    .orEmpty()
                    .ifBlank { call.request.local.remoteHost }
                    .ifBlank { "unknown" }
            call.respond(
                service.resolve(
                    call.receive<ResolveInvitationLinkRequest>().token,
                    call.requestId(),
                    "public-resolve:$clientKey",
                ),
            )
        }
        get("/invitations/{accessId}/rsvp") {
            call.respond(service.read(parseUuidOrThrow(call.parameters["accessId"], "accessId"), call.bearerToken()))
        }
        put("/invitations/{accessId}/rsvp") {
            call.respond(
                service.submit(
                    parseUuidOrThrow(call.parameters["accessId"], "accessId"),
                    call.bearerToken(),
                    call.receive<PublicRsvpRequest>(),
                    call.request.header("Idempotency-Key"),
                    call.requestId(),
                ),
            )
        }
    }
}

private fun io.ktor.server.application.ApplicationCall.bearerToken(): String {
    val header =
        request.header(HttpHeaders.Authorization) ?: throw com.happiguest.backend.common
            .ApiException(401, com.happiguest.backend.common.ErrorCode.UNAUTHORIZED, "Authentification requise.")
    return header.removePrefix("Bearer ").takeIf { header.startsWith("Bearer ") && it.isNotBlank() }
        ?: throw com.happiguest.backend.common
            .ApiException(401, com.happiguest.backend.common.ErrorCode.UNAUTHORIZED, "Jeton invité invalide.")
}
