package com.happiguest.backend.publicrsvp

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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@Testcontainers
class PublicRsvpContractTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `invalid guest link returns structured not found error`() =
        testApplication {
            val config =
                AppConfig.fromEnvironment(
                    mapOf(
                        "DATABASE_URL" to postgres.jdbcUrl,
                        "DATABASE_USER" to postgres.username,
                        "DATABASE_PASSWORD" to postgres.password,
                        "JWT_SECRET" to "12345678901234567890123456789012",
                        "CORS_ALLOWED_ORIGINS" to "https://invite.happinesskolwezi.com",
                    ),
                )
            val database = DatabaseFactory(config)
            database.connect()
            application { module(config, database) }

            val response =
                client.post("/api/v1/public/invitation-links/resolve") {
                    contentType(ContentType.Application.Json)
                    header(HttpHeaders.Origin, "https://invite.happinesskolwezi.com")
                    setBody("{\"token\":\"not-a-real-token\"}")
                }

            assertEquals(HttpStatusCode.NotFound, response.status)
            assertTrue(response.bodyAsText().contains("INVITATION_LINK_NOT_FOUND"))
        }
}
