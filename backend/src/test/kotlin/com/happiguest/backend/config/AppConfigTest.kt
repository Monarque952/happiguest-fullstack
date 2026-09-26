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
                ),
            )

        assertEquals("runtime", config.databaseUser)
        assertEquals("migration", config.migrationDatabaseUser)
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
}
