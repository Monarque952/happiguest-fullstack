package com.happiguest.backend.publicrsvp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class InvitationAccessTokenTest {
    @Test
    fun `generated tokens are opaque and only their hash is stable`() {
        val first = InvitationAccessToken.generate()
        val second = InvitationAccessToken.generate()

        assertTrue(first.raw.length >= 32)
        assertTrue(first.raw.all { it.isLetterOrDigit() || it == '-' || it == '_' })
        assertEquals(64, first.hash.length)
        assertEquals(first.hash, InvitationAccessToken.hash(first.raw))
        assertNotEquals(first.raw, second.raw)
        assertNotEquals(first.hash, second.hash)
        assertFalse(first.hash.contains(first.raw))
    }
}
