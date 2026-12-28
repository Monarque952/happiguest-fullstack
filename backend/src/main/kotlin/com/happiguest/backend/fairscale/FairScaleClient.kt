package com.happiguest.backend.fairscale

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.UUID

class FairScaleClient(
    private val baseUrl: String,
    private val internalKey: String,
    private val tenantCode: String,
    timeout: Duration = Duration.ofSeconds(15),
    private val json: Json = Json { ignoreUnknownKeys = true },
) {
    private val http = HttpClient.newBuilder().connectTimeout(timeout).build()
    private val requestTimeout = timeout

    fun checkout(
        externalRef: String,
        request: FairScaleCheckoutRequest,
        customerExternalId: String,
        idempotencyKey: String,
    ): FairScaleRemoteCheckout {
        val quote =
            post(
                "/v1/quotes",
                buildJsonObject {
                    put("tenantCode", JsonPrimitive(tenantCode))
                    put("externalRef", JsonPrimitive(externalRef))
                    put("planCode", JsonPrimitive(request.planCode))
                    put("currency", JsonPrimitive(request.currency))
                    put("billingPeriod", JsonPrimitive(request.billingPeriod))
                    put(
                        "addOnCodes",
                        kotlinx.serialization.json.buildJsonArray {
                            request.addOnCodes.forEach { add(JsonPrimitive(it)) }
                        },
                    )
                },
            )
        val quoteId = quote.string("id")
        val accepted =
            post(
                "/v1/quotes/${encode(quoteId)}/accept",
                buildJsonObject {
                    put("tenantCode", JsonPrimitive(tenantCode))
                    put("customerExternalRef", JsonPrimitive(customerExternalId))
                    put(
                        "entitlementCodes",
                        kotlinx.serialization.json.buildJsonArray {
                            add(JsonPrimitive("happiguest:${request.planCode}"))
                        },
                    )
                },
            )
        val subscription = accepted.obj("subscription")
        val invoice = accepted.obj("invoice")
        val payment =
            post(
                "/v1/invoices/${encode(invoice.string("id"))}/pay",
                buildJsonObject {
                    put("country", JsonPrimitive(request.country))
                    put("phone", JsonPrimitive(request.phone))
                    put("customerExternalId", JsonPrimitive(customerExternalId))
                    put("idempotencyKey", JsonPrimitive(idempotencyKey))
                },
            )
        return FairScaleRemoteCheckout(
            quoteId = quoteId,
            subscriptionId = subscription.string("id"),
            invoiceId = invoice.string("id"),
            paymentIntentId = payment.string("id"),
            amountMinor = invoice.string("amountMinor"),
            currency = invoice.string("currency"),
            status = payment.string("status"),
        )
    }

    fun payment(paymentIntentId: String): JsonObject = get("/v1/payment-intents/${encode(paymentIntentId)}")

    fun checkoutOrder(
        externalRef: String,
        request: FairScaleOrderCheckoutRequest,
        customerExternalId: String,
        idempotencyKey: String,
    ): FairScaleRemoteOrderCheckout {
        val order =
            post(
                "/v1/commerce-orders",
                buildJsonObject {
                    put("tenantCode", JsonPrimitive(tenantCode))
                    put("externalRef", JsonPrimitive(externalRef))
                    put("currency", JsonPrimitive(request.currency.trim().uppercase()))
                    put("customerExternalRef", JsonPrimitive(customerExternalId))
                    put(
                        "lineItems",
                        kotlinx.serialization.json.buildJsonArray {
                            request.lineItems.forEach { item ->
                                add(
                                    buildJsonObject {
                                        put("code", JsonPrimitive(item.code))
                                        put("name", JsonPrimitive(item.name))
                                        put("quantity", JsonPrimitive(item.quantity))
                                        put("unitAmountMinor", JsonPrimitive(item.unitAmountMinor))
                                    },
                                )
                            }
                        },
                    )
                },
            )
        val invoiceId = order.string("invoiceId")
        val payment =
            post(
                "/v1/invoices/${encode(invoiceId)}/pay",
                buildJsonObject {
                    put("country", JsonPrimitive(request.country.trim().uppercase()))
                    put("phone", JsonPrimitive(request.phone.trim()))
                    put("customerExternalId", JsonPrimitive(customerExternalId))
                    put("idempotencyKey", JsonPrimitive(idempotencyKey))
                },
            )
        return FairScaleRemoteOrderCheckout(
            orderId = order.string("orderId"),
            invoiceId = invoiceId,
            paymentIntentId = payment.string("id"),
            amountMinor = order.string("totalMinor"),
            currency = order.string("currency"),
            status = payment.string("status"),
        )
    }

    private fun post(
        path: String,
        body: JsonObject,
    ): JsonObject = request("POST", path, body.toString())

    private fun get(path: String): JsonObject = request("GET", path, null)

    private fun request(
        method: String,
        path: String,
        body: String?,
    ): JsonObject {
        if (internalKey.isBlank()) throw FairScaleException("FairScale integration is not configured")
        val builder =
            HttpRequest
                .newBuilder()
                .uri(URI.create(baseUrl.trimEnd('/') + path))
                .timeout(requestTimeout)
                .header("accept", "application/json")
                .header("content-type", "application/json")
                .header("x-fairscale-internal-key", internalKey)
                .header("x-fairscale-tenant", tenantCode)
                .header("x-correlation-id", UUID.randomUUID().toString())
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody())
        } else {
            builder.method(method, HttpRequest.BodyPublishers.ofString(body))
        }
        val response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() !in 200..299) {
            throw FairScaleException("FairScale returned HTTP ${response.statusCode()}")
        }
        return json.parseToJsonElement(response.body()).jsonObject
    }

    private fun encode(value: String) = java.net.URLEncoder.encode(value, Charsets.UTF_8)

    private fun JsonObject.string(name: String): String =
        this[name]?.jsonPrimitive?.content
            ?: throw FairScaleException("FairScale response missing $name")

    private fun JsonObject.obj(name: String): JsonObject =
        this[name]?.jsonObject
            ?: throw FairScaleException("FairScale response missing $name")
}

data class FairScaleRemoteCheckout(
    val quoteId: String,
    val subscriptionId: String,
    val invoiceId: String,
    val paymentIntentId: String,
    val amountMinor: String,
    val currency: String,
    val status: String,
)

data class FairScaleRemoteOrderCheckout(
    val orderId: String,
    val invoiceId: String,
    val paymentIntentId: String,
    val amountMinor: String,
    val currency: String,
    val status: String,
)

class FairScaleException(
    message: String,
) : RuntimeException(message)
