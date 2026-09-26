package com.happiguest.backend.platform

import com.happiguest.backend.auth.AuthenticatedUser
import com.happiguest.backend.auth.JwtService
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.module
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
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
class EventLifecycleHttpTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `admin can create and archive an event through the versioned api`() =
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
            val adminId = UUID.randomUUID()
            database.transaction {
                prepareStatement(
                    "INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, 'platform-admin', 'Platform Admin', 'hash', 'ADMIN')",
                ).use {
                    it.setObject(1, adminId)
                    it.executeUpdate()
                }
            }
            val token = JwtService(config).createAccessToken(AuthenticatedUser(adminId.toString(), "platform-admin", "ADMIN")).first
            application { module(config, database) }

            val organization =
                client.post("/api/v1/organizations") {
                    bearer(token)
                    contentType(ContentType.Application.Json)
                    setBody("{\"name\":\"HappiGuest Weddings\",\"slug\":\"happiguest-weddings\"}")
                }
            assertEquals(HttpStatusCode.OK, organization.status)
            val organizationId = Regex("\"id\":\"([^\"]+)\"").find(organization.bodyAsText())!!.groupValues[1]

            val event =
                client.post("/api/v1/organizations/$organizationId/events") {
                    bearer(token)
                    contentType(ContentType.Application.Json)
                    setBody("{\"name\":\"Mariage Landry & Winnie\"}")
                }
            assertEquals(HttpStatusCode.OK, event.status)
            val eventId = Regex("\"id\":\"([^\"]+)\"").find(event.bodyAsText())!!.groupValues[1]

            val archived =
                client.post("/api/v1/events/$eventId/archive") {
                    bearer(token)
                }
            assertEquals(HttpStatusCode.OK, archived.status)
            assertTrue(archived.bodyAsText().contains("ARCHIVED"))
            database.close()
        }

    private fun io.ktor.client.request.HttpRequestBuilder.bearer(token: String) {
        header(HttpHeaders.Authorization, "Bearer $token")
    }
}
