package com.happiguest.backend.fairscale

import com.happiguest.backend.common.currentUser
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.database.DatabaseFactory
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.request.receiveText
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.fairScaleRoutes(
    service: FairScaleBillingService,
    database: DatabaseFactory,
) {
    authenticate("auth-jwt") {
        route("/api/v1/organizations/{organizationId}/billing") {
            post("/checkout") {
                val organizationId = parseUuidOrThrow(call.parameters["organizationId"], "organizationId")
                call.respond(service.checkout(organizationId, call.receive(), call.currentUser(database)))
            }
            post("/checkout-order") {
                val organizationId = parseUuidOrThrow(call.parameters["organizationId"], "organizationId")
                call.respond(service.checkoutOrder(organizationId, call.receive(), call.currentUser(database)))
            }
            post("/checkout-quote") {
                val organizationId = parseUuidOrThrow(call.parameters["organizationId"], "organizationId")
                call.respond(service.checkoutQuote(organizationId, call.receive(), call.currentUser(database)))
            }
            get {
                val organizationId = parseUuidOrThrow(call.parameters["organizationId"], "organizationId")
                call.respond(service.list(organizationId, call.currentUser(database)))
            }
            get("/{billingId}") {
                val organizationId = parseUuidOrThrow(call.parameters["organizationId"], "organizationId")
                val billingId = parseUuidOrThrow(call.parameters["billingId"], "billingId")
                call.respond(service.status(organizationId, billingId, call.currentUser(database)))
            }
        }
    }
    post("/api/v1/webhooks/fairscale") {
        val accepted =
            service.receiveWebhook(
                call.receiveText(),
                call.request.headers["x-fairscale-signature"],
                call.request.headers["x-fairscale-event-id"],
                call.request.headers["x-fairscale-event-type"],
            )
        call.respond(mapOf("accepted" to accepted))
    }
}
