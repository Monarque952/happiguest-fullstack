package com.happiguest.backend.users

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@Testcontainers
class UserReadPostgresTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `admin can read one user and disabled user sessions are revoked`() {
        val database = database()
        database.connect()
        try {
            val userId = UUID.randomUUID()
            database.transaction {
                prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, 'Read User', 'hash', 'AGENT')").use {
                    it.setObject(1, userId)
                    it.setString(2, "read-$userId")
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO refresh_tokens(id, user_id, token_hash, expires_at) VALUES (?, ?, ?, CURRENT_TIMESTAMP + INTERVAL '1 day')").use {
                    it.setObject(1, UUID.randomUUID())
                    it.setObject(2, userId)
                    it.setString(3, "hash-$userId")
                    it.executeUpdate()
                }
            }
            val service = UserService(database)
            val user = service.get(userId)
            assertEquals(userId.toString(), user?.id)
            service.setActive(userId, false, userId, "test-disable")
            database.transaction {
                prepareStatement("SELECT COUNT(*) FROM refresh_tokens WHERE user_id = ? AND revoked_at IS NULL").use {
                    it.setObject(1, userId)
                    it.executeQuery().use { rows ->
                        rows.next()
                        assertEquals(0, rows.getInt(1))
                    }
                }
            }
            assertFailsWith<ApiException> { service.get(UUID.randomUUID()) }
        } finally {
            database.close()
        }
    }

    private fun database(): DatabaseFactory =
        DatabaseFactory(
            AppConfig.fromEnvironment(
                mapOf(
                    "DATABASE_URL" to postgres.jdbcUrl,
                    "DATABASE_USER" to postgres.username,
                    "DATABASE_PASSWORD" to postgres.password,
                    "JWT_SECRET" to "12345678901234567890123456789012",
                ),
            ),
        )
}
