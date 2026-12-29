package com.happiguest.backend.unifiedqr

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class UnifiedQrCryptoTest {
    @Test
    fun `encrypts and decrypts without storing raw token`() {
        val crypto = UnifiedQrCrypto("test-only-credential-key")
        val raw = "https://invite.happinesskolwezi.com/i/opaque-token-value"

        val encrypted = crypto.encrypt(raw)

        assertNotEquals(raw, encrypted)
        assertEquals(raw, crypto.decrypt(encrypted))
    }

    @Test
    fun `same token gets fresh ciphertext`() {
        val crypto = UnifiedQrCrypto("test-only-credential-key")
        val raw = "opaque-token-value"

        assertNotEquals(crypto.encrypt(raw), crypto.encrypt(raw))
    }
}
