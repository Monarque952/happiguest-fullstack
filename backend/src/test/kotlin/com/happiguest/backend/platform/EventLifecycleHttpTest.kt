package com.happiguest.backend.platform

import com.happiguest.backend.auth.AuthenticatedUser
import com.happiguest.backend.auth.JwtService
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.module
import io.ktor.client.request.get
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
            val archivedOperationalContext =
                client.get("/api/v1/invitations") {
                    bearer(token)
                    header("X-Event-ID", eventId)
                }
            assertEquals(HttpStatusCode.Forbidden, archivedOperationalContext.status)
            database.close()
        }

    @Test
    fun `admin can assign and revoke an event membership`() =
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
            val agentId = UUID.randomUUID()
            database.transaction {
                prepareStatement(
                    "INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, 'platform-admin-membership', 'Platform Admin', 'hash', 'ADMIN'), (?, 'event-agent-membership', 'Event Agent', 'hash', 'AGENT')",
                ).use {
                    it.setObject(1, adminId)
                    it.setObject(2, agentId)
                    it.executeUpdate()
                }
            }
            val jwt = JwtService(config)
            val adminToken = jwt.createAccessToken(AuthenticatedUser(adminId.toString(), "platform-admin-membership", "ADMIN")).first
            val agentToken = jwt.createAccessToken(AuthenticatedUser(agentId.toString(), "event-agent-membership", "AGENT")).first
            application { module(config, database) }

            val organization =
                client.post("/api/v1/organizations") {
                    bearer(adminToken)
                    contentType(ContentType.Application.Json)
                    setBody("{\"name\":\"Membership Weddings\",\"slug\":\"membership-weddings\"}")
                }
            val organizationId = Regex("\"id\":\"([^\"]+)\"").find(organization.bodyAsText())!!.groupValues[1]
            val event =
                client.post("/api/v1/organizations/$organizationId/events") {
                    bearer(adminToken)
                    contentType(ContentType.Application.Json)
                    setBody("{\"name\":\"Membership Event\"}")
                }
            val eventId = Regex("\"id\":\"([^\"]+)\"").find(event.bodyAsText())!!.groupValues[1]

            val organizationEvents = client.get("/api/v1/organizations/$organizationId/events") { bearer(adminToken) }
            assertEquals(HttpStatusCode.OK, organizationEvents.status)
            assertTrue(organizationEvents.bodyAsText().contains(eventId))

            val created =
                client.post("/api/v1/events/$eventId/memberships") {
                    bearer(adminToken)
                    contentType(ContentType.Application.Json)
                    setBody("{\"userId\":\"$agentId\",\"role\":\"CHECKIN_AGENT\"}")
                }
            assertEquals(HttpStatusCode.OK, created.status)
            val membershipId = Regex("\"id\":\"([^\"]+)\"").find(created.bodyAsText())!!.groupValues[1]

            val listed = client.get("/api/v1/events/$eventId/memberships") { bearer(adminToken) }
            assertEquals(HttpStatusCode.OK, listed.status)
            assertTrue(listed.bodyAsText().contains(agentId.toString()))

            val agentEvents = client.get("/api/v1/me/events") { bearer(agentToken) }
            assertEquals(HttpStatusCode.OK, agentEvents.status)
            assertTrue(agentEvents.bodyAsText().contains(eventId))

            val agentCannotListMembers = client.get("/api/v1/events/$eventId/memberships") { bearer(agentToken) }
            assertEquals(HttpStatusCode.Forbidden, agentCannotListMembers.status)

            val revoked = client.post("/api/v1/events/$eventId/memberships/$membershipId/revoke") { bearer(adminToken) }
            assertEquals(HttpStatusCode.OK, revoked.status)

            val revokedAgentEvents = client.get("/api/v1/me/events") { bearer(agentToken) }
            assertEquals(HttpStatusCode.OK, revokedAgentEvents.status)
            assertTrue(revokedAgentEvents.bodyAsText().contains(eventId))
            assertTrue(revokedAgentEvents.bodyAsText().contains("REVOKED"))
            val revokedAgentAccess = client.get("/api/v1/events/$eventId") { bearer(agentToken) }
            assertEquals(HttpStatusCode.Forbidden, revokedAgentAccess.status)
            database.close()
        }

    @Test
    fun `event owner can manage invitations and tables only inside their event`() =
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
            val ownerId = UUID.randomUUID()
            val agentId = UUID.randomUUID()
            database.transaction {
                prepareStatement(
                    "INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, 'contract-admin', 'Contract Admin', 'hash', 'ADMIN'), (?, 'contract-owner', 'Contract Owner', 'hash', 'AGENT'), (?, 'contract-agent', 'Contract Agent', 'hash', 'AGENT')",
                ).use {
                    it.setObject(1, adminId)
                    it.setObject(2, ownerId)
                    it.setObject(3, agentId)
                    it.executeUpdate()
                }
            }
            val jwt = JwtService(config)
            val adminToken = jwt.createAccessToken(AuthenticatedUser(adminId.toString(), "contract-admin", "ADMIN")).first
            val ownerToken = jwt.createAccessToken(AuthenticatedUser(ownerId.toString(), "contract-owner", "AGENT")).first
            val agentToken = jwt.createAccessToken(AuthenticatedUser(agentId.toString(), "contract-agent", "AGENT")).first
            application { module(config, database) }

            val organization =
                client.post("/api/v1/organizations") {
                    bearer(adminToken)
                    contentType(ContentType.Application.Json)
                    setBody("{\"name\":\"Contract Weddings\",\"slug\":\"contract-weddings-${UUID.randomUUID()}\"}")
                }
            val organizationId = Regex("\"id\":\"([^\"]+)\"").find(organization.bodyAsText())!!.groupValues[1]
            val event =
                client.post("/api/v1/organizations/$organizationId/events") {
                    bearer(adminToken)
                    contentType(ContentType.Application.Json)
                    setBody("{\"name\":\"Contract Event\"}")
                }
            val eventId = Regex("\"id\":\"([^\"]+)\"").find(event.bodyAsText())!!.groupValues[1]
            database.transaction {
                prepareStatement("INSERT INTO event_memberships(id, event_id, user_id, role, status) VALUES (?, ?, ?, 'EVENT_OWNER', 'ACTIVE'), (?, ?, ?, 'CHECKIN_AGENT', 'ACTIVE')").use {
                    it.setObject(1, UUID.randomUUID())
                    it.setObject(2, UUID.fromString(eventId))
                    it.setObject(3, ownerId)
                    it.setObject(4, UUID.randomUUID())
                    it.setObject(5, UUID.fromString(eventId))
                    it.setObject(6, agentId)
                    it.executeUpdate()
                }
            }

            val ownerTable =
                client.post("/api/v1/tables") {
                    bearer(ownerToken)
                    header("X-Event-ID", eventId)
                    contentType(ContentType.Application.Json)
                    setBody("{\"name\":\"Owner Table\",\"capacity\":8}")
                }
            assertEquals(HttpStatusCode.OK, ownerTable.status)
            val agentTable =
                client.post("/api/v1/tables") {
                    bearer(agentToken)
                    header("X-Event-ID", eventId)
                    contentType(ContentType.Application.Json)
                    setBody("{\"name\":\"Forbidden Table\"}")
                }
            assertEquals(HttpStatusCode.Forbidden, agentTable.status)
            val ownerInvitation =
                client.post("/api/v1/invitations") {
                    bearer(ownerToken)
                    header("X-Event-ID", eventId)
                    contentType(ContentType.Application.Json)
                    setBody("{\"qrValue\":\"contract-${UUID.randomUUID()}\",\"displayName\":\"Owner Invitation\",\"type\":\"SINGLE\",\"capacity\":1,\"guests\":[]}")
                }
            assertEquals(HttpStatusCode.OK, ownerInvitation.status)
            val agentInvitation =
                client.post("/api/v1/invitations") {
                    bearer(agentToken)
                    header("X-Event-ID", eventId)
                    contentType(ContentType.Application.Json)
                    setBody("{\"qrValue\":\"forbidden-${UUID.randomUUID()}\",\"displayName\":\"Forbidden Invitation\",\"type\":\"SINGLE\",\"capacity\":1,\"guests\":[]}")
                }
            assertEquals(HttpStatusCode.Forbidden, agentInvitation.status)
            database.close()
        }

    private fun io.ktor.client.request.HttpRequestBuilder.bearer(token: String) {
        header(HttpHeaders.Authorization, "Bearer $token")
    }
}
