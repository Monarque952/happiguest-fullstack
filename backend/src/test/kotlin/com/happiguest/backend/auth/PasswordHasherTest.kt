package com.happiguest.backend.auth

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class PasswordHasherTest {
    @Test
    fun `argon2id verifies correct password and rejects wrong password`() {
        val hasher = PasswordHasher()
        val hash = hasher.hash("correct-happiguest-password")

        assertNotEquals("correct-happiguest-password", hash)
        assertTrue(hasher.verify(hash, "correct-happiguest-password"))
        assertFalse(hasher.verify(hash, "wrong-password"))
    }
}
