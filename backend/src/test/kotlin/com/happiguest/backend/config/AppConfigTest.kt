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
        assertEquals(30, config.refreshTokenTtlDays)
        assertEquals(10, config.loginRateLimitMaxFailures)
        assertEquals(60, config.loginRateLimitWindowSeconds)
        assertEquals(emptySet(), config.corsAllowedOrigins)
        assertEquals(config.databaseUser, config.migrationDatabaseUser)
        assertEquals(config.databasePassword, config.migrationDatabasePassword)
    }

    @Test
    fun `production accepts separate migration credentials`() {
        val config =
            AppConfig.fromEnvironment(
                mapOf(
                    "APP_ENV" to "production",
                    "JWT_SECRET" to "12345678901234567890123456789012",
                    "DATABASE_URL" to "jdbc:postgresql://db.internal:5432/happiguest",
                    "DATABASE_USER" to "runtime",
                    "DATABASE_PASSWORD" to "runtime-password",
                    "MIGRATION_DATABASE_USER" to "migration",
                    "MIGRATION_DATABASE_PASSWORD" to "migration-password",
                    "FAIRSCALE_INTERNAL_KEY" to "fairscale-internal-key-012345678901234567890123",
                    "FAIRSCALE_WEBHOOK_SECRET" to "fairscale-webhook-secret-012345678901234567890123",
                ),
            )

        assertEquals("runtime", config.databaseUser)
        assertEquals("migration", config.migrationDatabaseUser)
    }

    @Test
    fun `production requires a complete FairScale service configuration`() {
        assertFailsWith<IllegalArgumentException> {
            AppConfig.fromEnvironment(
                mapOf(
                    "APP_ENV" to "production",
                    "JWT_SECRET" to "12345678901234567890123456789012",
                    "DATABASE_URL" to "jdbc:postgresql://db.internal:5432/happiguest",
                    "DATABASE_USER" to "runtime",
                    "DATABASE_PASSWORD" to "runtime-password",
                ),
            )
        }
    }

    @Test
    fun `production rejects a non HTTPS FairScale endpoint`() {
        assertFailsWith<IllegalArgumentException> {
            AppConfig.fromEnvironment(
                mapOf(
                    "APP_ENV" to "production",
                    "JWT_SECRET" to "12345678901234567890123456789012",
                    "DATABASE_URL" to "jdbc:postgresql://db.internal:5432/happiguest",
                    "DATABASE_USER" to "runtime",
                    "DATABASE_PASSWORD" to "runtime-password",
                    "FAIRSCALE_BASE_URL" to "http://fairscale.internal",
                    "FAIRSCALE_INTERNAL_KEY" to "fairscale-internal-key-012345678901234567890123",
                    "FAIRSCALE_WEBHOOK_SECRET" to "fairscale-webhook-secret-012345678901234567890123",
                ),
            )
        }
    }

    @Test
    fun `production rejects missing database credentials`() {
        assertFailsWith<IllegalArgumentException> {
            AppConfig.fromEnvironment(
                mapOf(
                    "APP_ENV" to "production",
                    "JWT_SECRET" to "12345678901234567890123456789012",
                ),
            )
        }
    }

    @Test
    fun `configuration parses cors and distributed rate limit settings`() {
        val config =
            AppConfig.fromEnvironment(
                mapOf(
                    "APP_ENV" to "development",
                    "CORS_ALLOWED_ORIGINS" to "https://admin.example, https://guest.example",
                    "LOGIN_RATE_LIMIT_MAX_FAILURES" to "5",
                    "LOGIN_RATE_LIMIT_WINDOW_SECONDS" to "30",
                ),
            )

        assertEquals(setOf("https://admin.example", "https://guest.example"), config.corsAllowedOrigins)
        assertEquals(5, config.loginRateLimitMaxFailures)
        assertEquals(30, config.loginRateLimitWindowSeconds)
    }

    @Test
    fun `configuration rejects wildcard cors`() {
        assertFailsWith<IllegalArgumentException> {
            AppConfig.fromEnvironment(mapOf("CORS_ALLOWED_ORIGINS" to "*"))
        }
    }
}
