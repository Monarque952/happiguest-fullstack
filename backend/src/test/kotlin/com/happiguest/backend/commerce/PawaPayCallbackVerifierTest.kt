package com.happiguest.backend.commerce

import java.nio.charset.StandardCharsets
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.Signature
import java.time.Instant
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PawaPayCallbackVerifierTest {
    @Test
    fun `accepts a valid signed callback and rejects a changed body`() {
        val keyPair = KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair()
        val body = "{\"depositId\":\"11111111-1111-4111-8111-111111111111\",\"status\":\"COMPLETED\"}".toByteArray()
        val callbackUrl = "https://guest-api.example.test/api/v1/webhooks/pawapay"
        val created = Instant.now().epochSecond
        val digest = "sha-512=:${Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-512").digest(body))}:"
        val contentType = "application/json"
        val params = "(\"@method\" \"@authority\" \"@path\" \"content-digest\" \"content-type\");alg=\"ecdsa-p256-sha256\";keyid=\"PAWAPAY_TEST\";created=$created;expires=${created + 60}"
        val base =
            listOf(
                "\"@method\": POST",
                "\"@authority\": guest-api.example.test",
                "\"@path\": /api/v1/webhooks/pawapay",
                "\"content-digest\": $digest",
                "\"content-type\": $contentType",
                "\"@signature-params\": $params",
            ).joinToString("\n")
        val signer =
            Signature.getInstance("SHA256withECDSA").apply {
                initSign(keyPair.private)
                update(base.toByteArray(StandardCharsets.UTF_8))
            }
        val headers =
            mapOf(
                "content-digest" to digest,
                "content-type" to contentType,
                "signature-input" to "sig-pp=$params",
                "signature" to "sig-pp=:${Base64.getEncoder().encodeToString(signer.sign())}:",
            )
        val publicKey = "-----BEGIN PUBLIC KEY-----\n${Base64.getMimeEncoder(64, "\n".toByteArray()).encodeToString(keyPair.public.encoded)}\n-----END PUBLIC KEY-----"
        val verifier = PawaPayCallbackVerifier()
        assertTrue(verifier.verify("POST", callbackUrl, headers, body, mapOf("PAWAPAY_TEST" to publicKey), created))
        assertFalse(verifier.verify("POST", callbackUrl, headers, "changed".toByteArray(), mapOf("PAWAPAY_TEST" to publicKey), created))
    }

    @Test
    fun `requires a token only when PawaPay is enabled`() {
        val disabled = PawaPaySettings.fromEnvironment(mapOf("PAWAPAY_ENABLED" to "false"))
        assertFalse(disabled.enabled)
        val enabledWithoutToken = runCatching { PawaPaySettings.fromEnvironment(mapOf("PAWAPAY_ENABLED" to "true")) }
        assertTrue(enabledWithoutToken.isFailure)
    }
}
