package com.happiguest.backend.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AppConfigTest {
    @Test
    fun `production rejects short jwt secret`() {
        assertFailsWith<IllegalArgumentException> {
            AppConfig.fromEnvironment(mapOf("APP_ENV" to "production", "JWT_SECRET" to "short"))
        }
    }

    @Test
    fun `development uses safe local defaults and short access ttl`() {
        val config = AppConfig.fromEnvironment(emptyMap())

        assertEquals("development", config.environment)
        assertEquals(15, config.accessTokenTtlMinutes)
    }
}
