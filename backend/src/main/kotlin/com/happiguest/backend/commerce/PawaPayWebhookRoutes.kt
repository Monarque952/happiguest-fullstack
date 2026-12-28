package com.happiguest.backend.commerce

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receiveText
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.json.Json
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID

private val pawaPayJson =
    Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

class PawaPayPayments(
    database: com.happiguest.backend.database.DatabaseFactory,
    enabled: Boolean,
) : SandboxPayments(database, enabled, "PAWAPAY")

fun Route.pawaPayWebhookRoutes(
    client: PawaPayClient,
    settings: PawaPaySettings,
    payments: PawaPayPayments,
) {
    post("/api/v1/webhooks/pawapay/deposit") {
        val callbackUrl = settings.callbackUrl ?: throw ApiException(503, ErrorCode.CONFLICT, "Callback PawaPay non configuré.")
        val rawBody = call.receiveText()
        val headers =
            call.request.headers
                .entries()
                .associate { (key, values) -> key.lowercase() to values.firstOrNull().orEmpty() }
        val publicKeys = client.fetchPublicKeys()
        val verified = PawaPayCallbackVerifier().verify("POST", callbackUrl, headers, rawBody.toByteArray(), publicKeys)
        if (!verified) throw ApiException(401, ErrorCode.UNAUTHORIZED, "Signature PawaPay invalide.")
        val callback =
            runCatching { pawaPayJson.decodeFromString<PawaPayDepositCallback>(rawBody) }.getOrElse {
                throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Callback PawaPay invalide.")
            }
        val depositId =
            runCatching { UUID.fromString(callback.depositId) }.getOrElse {
                throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Identifiant de dépôt invalide.")
            }
        val current = client.checkDeposit(depositId)
        if (current.status != callback.status) {
            throw ApiException(409, ErrorCode.CONFLICT, "État PawaPay incohérent.")
        }
        if (callback.status == "COMPLETED") {
            val minor =
                runCatching {
                    BigDecimal(callback.amount).movePointRight(2).setScale(0, RoundingMode.UNNECESSARY).longValueExact()
                }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Montant PawaPay invalide.") }
            payments.settle(callback.depositId, callback.providerTransactionId ?: callback.depositId, minor, callback.currency, false)
        }
        call.respond(HttpStatusCode.Accepted, mapOf("status" to "accepted"))
    }
}
