package com.happiguest.backend.commerce

import com.happiguest.backend.common.ApiException
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.test.Test
import kotlin.test.assertFailsWith

class PaymentWebhookVerifierTest {
    @Test
    fun `signature covers timestamp and body and expires`() {
        val secret = "test-only-secret-01234567890123456789"
        val verifier = PaymentWebhookVerifier(secret)
        val body = "{\"amount\":100}"
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(secret.toByteArray(), "HmacSHA256"))
        val signature = mac.doFinal("1000.$body".toByteArray()).joinToString("") { "%02x".format(it) }
        verifier.verify(body, "1000", signature, 1000)
        assertFailsWith<ApiException> { verifier.verify(body + " ", "1000", signature, 1000) }
        assertFailsWith<ApiException> { verifier.verify(body, "1000", signature, 1301) }
        assertFailsWith<ApiException> { verifier.verify(body, "1000", null, 1000) }
    }
}
