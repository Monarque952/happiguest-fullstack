package com.happiguest.backend.auth

import kotlin.test.Test
import kotlin.test.assertEquals

class UsernameNormalizerTest {
    @Test
    fun `trims and folds username using root locale`() {
        assertEquals("monarque952", UsernameNormalizer.key("  Monarque952  "))
        assertEquals("monarque952", UsernameNormalizer.key("MONARQUE952"))
    }

    @Test
    fun `keeps stored display value separate from lookup key`() {
        assertEquals("Monarque952", UsernameNormalizer.stored("  Monarque952  "))
    }
}
