package com.happiguest.backend.platform

import com.happiguest.backend.auth.AuthenticatedUser
import com.happiguest.backend.auth.JwtService
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.module
import io.ktor.client.request.header
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

@Testcontainers
class TenantIsolationHttpTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `event membership prevents reading another event`() =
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
            val organizationId = UUID.randomUUID()
            val eventA = UUID.randomUUID()
            val eventB = UUID.randomUUID()
            database.transaction {
                prepareStatement(
                    "INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, 'tenant-agent', 'Tenant Agent', 'hash', 'AGENT')",
                ).use {
                    it.setObject(1, userId)
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO organizations(id, name, slug) VALUES (?, 'Tenant Org', ?)").use {
                    it.setObject(1, organizationId)
                    it.setString(2, "tenant-$organizationId")
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO events(id, organization_id, name, status) VALUES (?, ?, 'Event A', 'ACTIVE'), (?, ?, 'Event B', 'ACTIVE')").use {
                    it.setObject(1, eventA)
                    it.setObject(2, organizationId)
                    it.setObject(3, eventB)
                    it.setObject(4, organizationId)
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO event_memberships(id, event_id, user_id, role, status) VALUES (?, ?, ?, 'CHECKIN_AGENT', 'ACTIVE')").use {
                    it.setObject(1, UUID.randomUUID())
                    it.setObject(2, eventA)
                    it.setObject(3, userId)
                    it.executeUpdate()
                }
            }
            val token = JwtService(config).createAccessToken(AuthenticatedUser(userId.toString(), "tenant-agent", "AGENT")).first
            application { module(config, database) }

            val eventAResponse = client.get("/api/v1/events/$eventA") { bearer(token) }
            val eventBResponse = client.get("/api/v1/events/$eventB") { bearer(token) }
            assertEquals(HttpStatusCode.OK, eventAResponse.status)
            assertEquals(HttpStatusCode.Forbidden, eventBResponse.status)
        }

    private fun io.ktor.client.request.HttpRequestBuilder.bearer(token: String) {
        header(HttpHeaders.Authorization, "Bearer $token")
    }
}
