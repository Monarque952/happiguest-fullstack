package com.happiguest.backend.tickets

import io.ktor.server.request.header
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.publicTicketRoutes(service: PublicTicketService) {
    route("/api/v1/public") {
        post("/ticket-links/resolve") {
            val clientKey =
                call.request
                    .header("X-Real-IP")
                    ?.trim()
                    .orEmpty()
                    .ifBlank { call.request.local.remoteHost }
                    .ifBlank { "unknown" }
            call.respond(service.resolve(call.receive<ResolvePublicTicketRequest>().token, clientKey))
        }
    }
}
