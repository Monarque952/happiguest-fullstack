package com.happiguest.backend.auth

import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.module
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@Testcontainers
class CaseInsensitiveAuthHttpTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `login accepts case and peripheral space variants without changing stored username`() =
        testApplication {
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
            val userId = UUID.randomUUID()
            database.transaction {
                prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, ?, ?, 'ADMIN')").use { statement ->
                    statement.setObject(1, userId)
                    statement.setString(2, "Monarque952")
                    statement.setString(3, "Monarque")
                    statement.setString(4, PasswordHasher().hash("valid-password-123"))
                    statement.executeUpdate()
                }
            }

            application { module(config, database) }

            val response =
                client.post("/api/v1/auth/login") {
                    contentType(ContentType.Application.Json)
                    setBody("{\"username\":\"  MONARQUE952  \",\"password\":\"valid-password-123\"}")
                }

            assertEquals(HttpStatusCode.OK, response.status)
            assertTrue(response.bodyAsText().contains("Monarque952"))
        }
}
