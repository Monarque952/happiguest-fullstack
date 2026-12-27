package com.happiguest.backend.commerce

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import io.ktor.server.request.receiveText
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** Verifies the UTF-8 payload before parsing a sandbox event. */
class PaymentWebhookVerifier(
    private val secret: String,
) {
    fun verify(
        body: String,
        timestamp: String?,
        signature: String?,
        now: Long =
            java.time.Instant
                .now()
                .epochSecond,
    ) {
        val time = timestamp?.toLongOrNull()
        if (secret.length < 32 || time == null || time < now - 300 || time > now + 300 ||
            signature == null || !signature.matches(Regex("[0-9a-f]{64}")) || body.toByteArray().size > 16384
        ) {
            throw ApiException(401, ErrorCode.UNAUTHORIZED, "Signature invalide.")
        }
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(secret.toByteArray(), "HmacSHA256"))
        val expected = mac.doFinal(("$timestamp.$body").toByteArray()).joinToString("") { "%02x".format(it) }
        if (!MessageDigest.isEqual(expected.toByteArray(), signature.toByteArray())) {
            throw ApiException(401, ErrorCode.UNAUTHORIZED, "Signature invalide.")
        }
    }
}

fun Route.sandboxWebhookRoutes(
    sandbox: SandboxPayments,
    secret: String,
) {
    post("/api/v1/sandbox/webhook") {
        val body = call.receiveText()
        PaymentWebhookVerifier(secret).verify(body, call.request.headers["X-Payment-Timestamp"], call.request.headers["X-Payment-Signature"])
        val event =
            runCatching { Json.decodeFromString<SandboxSettlement>(body) }.getOrElse {
                throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Événement invalide.")
            }
        sandbox.settle(event.reference, event.externalId, event.amount, event.currency, event.refund)
        call.respond(mapOf("status" to "accepted"))
    }
}
