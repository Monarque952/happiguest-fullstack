package com.happiguest.backend.commerce

import com.happiguest.backend.common.Role
import com.happiguest.backend.common.currentUser
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import com.happiguest.backend.database.DatabaseFactory
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import kotlinx.serialization.Serializable

@Serializable
data class CatalogRequest(
    val version: Int,
    val sku: String,
    val country: String,
    val currency: String,
    val unitMinor: Long,
    val minQty: Int,
    val maxQty: Int,
    val discountBps: Int,
    val taxBps: Int,
)

@Serializable
data class OrderRequest(
    val quoteId: String,
    val requestKey: String,
)

@Serializable
data class PaymentRequest(
    val orderId: String,
)

@Serializable
data class SandboxSettlement(
    val reference: String,
    val externalId: String,
    val amount: Long,
    val currency: String,
    val refund: Boolean,
)

@Serializable
data class CheckoutFlag(
    val enabled: Boolean,
)

fun Route.commerceRoutes(
    service: CommerceService,
    sandbox: SandboxPayments,
    database: DatabaseFactory,
) = authenticate("auth-jwt") {
    fun org(value: String?) = parseUuidOrThrow(value, "organizationId")
    get("/api/v1/me/organizations") {
        call.respond(service.organizations(call.currentUser(database).id))
    }
    post("/api/v1/commerce/catalog") {
        val actor = call.currentUser(database)
        if (actor.role != Role.ADMIN) {
            throw com.happiguest.backend.common
                .ApiException(403, com.happiguest.backend.common.ErrorCode.FORBIDDEN, "Acc�s refus�.")
        }
        service.publishCatalog(call.receive(), actor.id, call.requestId())
        call.respond(mapOf("status" to "published"))
    }
    post("/api/v1/organizations/{organizationId}/quotes") {
        call.respond(service.quote(call.currentUser(database).id, org(call.parameters["organizationId"]), call.receive()))
    }
    post("/api/v1/organizations/{organizationId}/orders") {
        val body = call.receive<OrderRequest>()
        call.respond(service.order(call.currentUser(database).id, org(call.parameters["organizationId"]), parseUuidOrThrow(body.quoteId, "quoteId"), body.requestKey, call.requestId()))
    }
    get("/api/v1/organizations/{organizationId}/entitlements") {
        call.respond(service.entitlements(call.currentUser(database).id, org(call.parameters["organizationId"])))
    }
    get("/api/v1/organizations/{organizationId}/orders") {
        call.respond(service.orders(call.currentUser(database).id, org(call.parameters["organizationId"])))
    }
    post("/api/v1/organizations/{organizationId}/payments") {
        val body = call.receive<PaymentRequest>()
        call.respond(mapOf("reference" to service.startPayment(call.currentUser(database).id, org(call.parameters["organizationId"]), parseUuidOrThrow(body.orderId, "orderId"))))
    }
    // Sandbox endpoints are never registered when the environment is production.
    if (System.getenv("APP_ENV") == "test" && System.getenv("COMMERCE_SANDBOX_ENABLED") == "true") {
        post("/api/v1/sandbox/settlements") {
            val actor = call.currentUser(database)
            if (actor.role != Role.ADMIN) {
                throw com.happiguest.backend.common
                    .ApiException(403, com.happiguest.backend.common.ErrorCode.FORBIDDEN, "Acc�s refus�.")
            }
            val body = call.receive<SandboxSettlement>()
            sandbox.settle(body.reference, body.externalId, body.amount, body.currency, body.refund)
            call.respond(mapOf("status" to "accepted"))
        }
    }
    post("/api/v1/organizations/{organizationId}/checkout-flag") {
        val actor = call.currentUser(database)
        if (actor.role != Role.ADMIN) {
            throw com.happiguest.backend.common
                .ApiException(403, com.happiguest.backend.common.ErrorCode.FORBIDDEN, "Acc�s refus�.")
        }
        service.setFlag(org(call.parameters["organizationId"]), call.receive<CheckoutFlag>().enabled, actor.id, call.requestId())
        call.respond(mapOf("status" to "updated"))
    }
}
