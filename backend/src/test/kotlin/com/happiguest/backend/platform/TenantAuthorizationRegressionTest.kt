package com.happiguest.backend.platform

import com.happiguest.backend.auth.AuthenticatedUser
import com.happiguest.backend.auth.JwtService
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.module
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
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

@Testcontainers
class TenantAuthorizationRegressionTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `event operations reject foreign resources and stale or global privileges`() =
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
            val owner = UUID.randomUUID()
            val admin = UUID.randomUUID()
            val orgA = UUID.randomUUID()
            val orgB = UUID.randomUUID()
            val eventA = UUID.randomUUID()
            val eventB = UUID.randomUUID()
            val tableB = UUID.randomUUID()
            database.transaction {
                prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, 'Owner', 'hash', 'AGENT'), (?, ?, 'Admin', 'hash', 'ADMIN')").use {
                    it.setObject(1, owner)
                    it.setString(2, "owner-$owner")
                    it.setObject(3, admin)
                    it.setString(4, "admin-$admin")
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO organizations(id, name, slug) VALUES (?, 'A', ?), (?, 'B', ?)").use {
                    it.setObject(1, orgA)
                    it.setString(2, "org-$orgA")
                    it.setObject(3, orgB)
                    it.setString(4, "org-$orgB")
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO events(id, organization_id, name, status) VALUES (?, ?, 'A', 'ACTIVE'), (?, ?, 'B', 'ACTIVE')").use {
                    it.setObject(1, eventA)
                    it.setObject(2, orgA)
                    it.setObject(3, eventB)
                    it.setObject(4, orgB)
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO event_memberships(id, event_id, user_id, role, status) VALUES (?, ?, ?, 'EVENT_OWNER', 'ACTIVE')").use {
                    it.setObject(1, UUID.randomUUID())
                    it.setObject(2, eventA)
                    it.setObject(3, owner)
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO event_tables(id, name, event_id) VALUES (?, 'Foreign table', ?)").use {
                    it.setObject(1, tableB)
                    it.setObject(2, eventB)
                    it.executeUpdate()
                }
            }
            val jwt = JwtService(config)
            val ownerToken = jwt.createAccessToken(AuthenticatedUser(owner.toString(), "owner-$owner", "AGENT")).first
            val adminToken = jwt.createAccessToken(AuthenticatedUser(admin.toString(), "admin-$admin", "ADMIN")).first
            application { module(config, database) }
            try {
                assertEquals(HttpStatusCode.OK, client.get("/api/v1/events/$eventA") { bearer(ownerToken) }.status)
                assertEquals(HttpStatusCode.Forbidden, client.get("/api/v1/events/$eventB") { bearer(ownerToken) }.status)
                assertEquals(HttpStatusCode.Forbidden, client.get("/api/v1/events/$eventB") { bearer(adminToken) }.status)
                assertEquals(
                    HttpStatusCode.Forbidden,
                    client
                        .patch("/api/v1/events/$eventB") {
                            bearer(adminToken)
                            contentType(ContentType.Application.Json)
                            setBody("""{"name":"Unauthorized"}""")
                        }.status,
                )
                assertEquals(HttpStatusCode.BadRequest, client.get("/api/v1/tables") { bearer(ownerToken) }.status)
                assertEquals(
                    HttpStatusCode.Forbidden,
                    client
                        .get("/api/v1/invitations") {
                            bearer(ownerToken)
                            header("X-Event-ID", eventB)
                        }.status,
                )
                assertEquals(
                    HttpStatusCode.BadRequest,
                    client
                        .post("/api/v1/invitations") {
                            bearer(ownerToken)
                            header("X-Event-ID", eventA)
                            contentType(ContentType.Application.Json)
                            setBody("""{"qrValue":"test-$owner","displayName":"Test","type":"SINGLE","capacity":1,"tableId":"$tableB"}""")
                        }.status,
                )
                database.transaction {
                    prepareStatement("UPDATE event_memberships SET status = 'REVOKED', revoked_at = CURRENT_TIMESTAMP WHERE event_id = ? AND user_id = ?").use {
                        it.setObject(1, eventA)
                        it.setObject(2, owner)
                        it.executeUpdate()
                    }
                }
                assertEquals(
                    HttpStatusCode.Forbidden,
                    client
                        .patch("/api/v1/events/$eventA") {
                            bearer(ownerToken)
                            contentType(ContentType.Application.Json)
                            setBody("""{"name":"Revoked"}""")
                        }.status,
                )
            } finally {
                database.close()
            }
        }

    private fun io.ktor.client.request.HttpRequestBuilder.bearer(token: String) {
        header(HttpHeaders.Authorization, "Bearer $token")
    }
}
