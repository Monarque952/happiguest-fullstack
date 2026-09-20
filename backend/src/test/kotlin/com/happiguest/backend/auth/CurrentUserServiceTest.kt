package com.happiguest.backend.auth

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.CurrentUserService
import com.happiguest.backend.common.ErrorCode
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
class CurrentUserServiceTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `current database role and active state override token metadata`() {
        val userId = UUID.randomUUID()
        val config =
            AppConfig.fromEnvironment(
                mapOf(
                    "DATABASE_URL" to postgres.jdbcUrl,
                    "DATABASE_USER" to postgres.username,
                    "DATABASE_PASSWORD" to postgres.password,
                    "JWT_SECRET" to "12345678901234567890123456789012",
                ),
            )
        val database = DatabaseFactory(config)
        database.connect()
        try {
            database.transaction {
                prepareStatement(
                    "INSERT INTO users(id, username, display_name, password_hash, role, active) VALUES (?, ?, ?, 'hash', 'SUPERVISOR', TRUE)",
                ).use { statement ->
                    statement.setObject(1, userId)
                    statement.setString(2, "user-$userId")
                    statement.setString(3, "Supervisor")
                    statement.executeUpdate()
                }
            }
            val service = CurrentUserService(database)
            assertEquals("SUPERVISOR", service.require(userId).role.name)
            assertEquals(false, service.require(userId).mustChangePassword)

            database.transaction {
                prepareStatement("UPDATE users SET role = 'AGENT', active = FALSE WHERE id = ?").use { statement ->
                    statement.setObject(1, userId)
                    statement.executeUpdate()
                }
            }
            assertEquals(ErrorCode.ACCOUNT_DISABLED, assertFailsWith<ApiException> { service.require(userId) }.code)

            database.transaction {
                prepareStatement("UPDATE users SET active = TRUE, role = 'AGENT' WHERE id = ?").use { statement ->
                    statement.setObject(1, userId)
                    statement.executeUpdate()
                }
            }
            assertEquals("AGENT", service.require(userId).role.name)

            database.transaction {
                prepareStatement("DELETE FROM users WHERE id = ?").use { statement ->
                    statement.setObject(1, userId)
                    statement.executeUpdate()
                }
            }
            assertEquals(ErrorCode.UNAUTHORIZED, assertFailsWith<ApiException> { service.require(userId) }.code)
        } finally {
            database.close()
        }
    }
}
