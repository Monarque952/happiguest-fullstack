package com.happiguest.backend

import com.happiguest.backend.auth.AuthenticatedUser
import com.happiguest.backend.auth.JwtService
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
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
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@Testcontainers
class ApplicationHttpTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `http authorization uses current role and protects QR and request errors`() =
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
            val agentId = UUID.randomUUID()
            val supervisorId = UUID.randomUUID()
            val adminId = UUID.randomUUID()
            val invitationId = UUID.randomUUID()
            val eventId = UUID.randomUUID()
            val orgId = UUID.randomUUID()
            val tableId = UUID.randomUUID()
            val checkInId = UUID.randomUUID()
            val qr = "I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4"
            database.transaction {
                prepareStatement(
                    "INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, ?, 'hash', 'AGENT'), (?, ?, ?, 'hash', 'SUPERVISOR'), (?, ?, ?, 'hash', 'ADMIN')",
                ).use { statement ->
                    statement.setObject(1, agentId)
                    statement.setString(2, "agent-$agentId")
                    statement.setString(3, "Agent")
                    statement.setObject(4, supervisorId)
                    statement.setString(5, "supervisor-$supervisorId")
                    statement.setString(6, "Supervisor")
                    statement.setObject(7, adminId)
                    statement.setString(8, "admin-$adminId")
                    statement.setString(9, "Admin")
                    statement.executeUpdate()
                }
                prepareStatement("INSERT INTO organizations(id, name, slug) VALUES (?, 'HTTP Org', ?)").use {
                    it.setObject(1, orgId)
                    it.setString(2, "http-$orgId")
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO events(id, organization_id, name, status) VALUES (?, ?, 'HTTP Event', 'ACTIVE')").use {
                    it.setObject(1, eventId)
                    it.setObject(2, orgId)
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO event_memberships(id, event_id, user_id, role, status) VALUES (?, ?, ?, 'CHECKIN_AGENT', 'ACTIVE'), (?, ?, ?, 'SUPERVISOR', 'ACTIVE'), (?, ?, ?, 'PLATFORM_ADMIN', 'ACTIVE')").use {
                    listOf(agentId, supervisorId, adminId).forEachIndexed { index, user ->
                        it.setObject(index * 3 + 1, UUID.randomUUID())
                        it.setObject(index * 3 + 2, eventId)
                        it.setObject(index * 3 + 3, user)
                    }
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO event_tables(id, name, event_id) VALUES (?, 'HTTP Table', ?)").use { statement ->
                    statement.setObject(1, tableId)
                    statement.setObject(2, eventId)
                    statement.executeUpdate()
                }
                prepareStatement("INSERT INTO invitations(id, qr_value, display_name, type, capacity, admitted_count, table_id, status, event_id) VALUES (?, ?, 'HTTP invitation', 'SINGLE', 1, 1, ?, 'USED', ?)").use { statement ->
                    statement.setObject(1, invitationId)
                    statement.setString(2, qr)
                    statement.setObject(3, tableId)
                    statement.setObject(4, eventId)
                    statement.executeUpdate()
                }
                prepareStatement("INSERT INTO check_ins(id, invitation_id, persons_count, agent_user_id, client_request_id, event_id) VALUES (?, ?, 1, ?, 'http-check-in', ?)").use { statement ->
                    statement.setObject(1, checkInId)
                    statement.setObject(2, invitationId)
                    statement.setObject(3, agentId)
                    statement.setObject(4, eventId)
                    statement.executeUpdate()
                }
            }
            val jwt = JwtService(config)
            val agentToken = jwt.createAccessToken(AuthenticatedUser(agentId.toString(), "agent", "AGENT")).first
            val supervisorToken = jwt.createAccessToken(AuthenticatedUser(supervisorId.toString(), "supervisor", "SUPERVISOR")).first
            val adminToken = jwt.createAccessToken(AuthenticatedUser(adminId.toString(), "admin", "ADMIN")).first

            application { module(config, database) }

            val malformedLogin =
                client.post("/api/v1/auth/login") {
                    contentType(ContentType.Application.Json)
                    setBody("{}")
                }
            assertEquals(HttpStatusCode.BadRequest, malformedLogin.status)
            assertTrue(malformedLogin.bodyAsText().contains("VALIDATION_ERROR"))

            val agentDashboard =
                client.get("/api/v1/statistics/dashboard") {
                    bearer(agentToken)
                    header("X-Event-ID", eventId)
                }
            assertEquals(HttpStatusCode.OK, agentDashboard.status)

            val agentResolve =
                client.post("/api/v1/invitations/resolve") {
                    bearer(agentToken)
                    header("X-Event-ID", eventId)
                    contentType(ContentType.Application.Json)
                    setBody("{\"qrValue\":\"$qr\"}")
                }
            assertEquals(HttpStatusCode.OK, agentResolve.status)
            assertFalse(agentResolve.bodyAsText().contains(qr))
            assertFalse(agentResolve.bodyAsText().contains("qrValue"))

            val adminResolve =
                client.post("/api/v1/invitations/resolve") {
                    bearer(adminToken)
                    header("X-Event-ID", eventId)
                    contentType(ContentType.Application.Json)
                    setBody("{\"qrValue\":\"$qr\"}")
                }
            assertEquals(HttpStatusCode.OK, adminResolve.status)
            assertTrue(adminResolve.bodyAsText().contains(qr))

            val exactQrSearch =
                client.get("/api/v1/invitations?query=$qr") {
                    bearer(agentToken)
                    header("X-Event-ID", eventId)
                }
            assertEquals(HttpStatusCode.OK, exactQrSearch.status)
            assertEquals("0", exactQrSearch.headers["X-Page"])
            assertEquals("50", exactQrSearch.headers["X-Page-Size"])
            assertEquals("false", exactQrSearch.headers["X-Has-Next"])
            assertTrue(exactQrSearch.bodyAsText().contains("HTTP invitation"))

            val invalidPagination =
                client.get("/api/v1/invitations?query=$qr&size=101") {
                    bearer(agentToken)
                    header("X-Event-ID", eventId)
                }
            assertEquals(HttpStatusCode.BadRequest, invalidPagination.status)
            assertTrue(invalidPagination.bodyAsText().contains("VALIDATION_ERROR"))

            val ownHistory =
                client.get("/api/v1/check-ins?agentId=$supervisorId") {
                    bearer(agentToken)
                    header("X-Event-ID", eventId)
                }
            assertEquals(HttpStatusCode.OK, ownHistory.status)
            assertEquals("0", ownHistory.headers["X-Page"])
            assertEquals("50", ownHistory.headers["X-Page-Size"])
            assertTrue(ownHistory.bodyAsText().contains(agentId.toString()))
            assertTrue(ownHistory.bodyAsText().contains("HTTP invitation"))
            assertTrue(ownHistory.bodyAsText().contains("Agent"))
            assertTrue(ownHistory.bodyAsText().contains("HTTP Table"))
            assertFalse(ownHistory.bodyAsText().contains(supervisorId.toString()))

            val invalidUuid =
                client.get("/api/v1/tables/not-a-uuid") {
                    bearer(agentToken)
                    header("X-Event-ID", eventId)
                    header("X-Request-ID", "http-invalid-uuid")
                }
            assertEquals(HttpStatusCode.BadRequest, invalidUuid.status)
            assertEquals("http-invalid-uuid", invalidUuid.headers["X-Request-ID"])
            assertTrue(invalidUuid.bodyAsText().contains("http-invalid-uuid"))

            val downgraded =
                client.post("/api/v1/check-ins/$checkInId/reverse") {
                    bearer(supervisorToken)
                    header("X-Event-ID", eventId)
                    contentType(ContentType.Application.Json)
                    setBody("{\"reason\":\"role changed\"}")
                }
            assertEquals(HttpStatusCode.OK, downgraded.status)
            database.transaction {
                prepareStatement("UPDATE users SET role = 'AGENT' WHERE id = ?").use { statement ->
                    statement.setObject(1, supervisorId)
                    statement.executeUpdate()
                }
            }
            val staleSupervisor =
                client.get("/api/v1/audit") {
                    bearer(supervisorToken)
                    header("X-Event-ID", eventId)
                }
            assertEquals(HttpStatusCode.Forbidden, staleSupervisor.status)
            database.transaction {
                prepareStatement("UPDATE users SET active = FALSE WHERE id = ?").use { statement ->
                    statement.setObject(1, agentId)
                    statement.executeUpdate()
                }
            }
            val disabledAgent =
                client.get("/api/v1/statistics/dashboard") {
                    bearer(agentToken)
                    header("X-Event-ID", eventId)
                }
            assertEquals(HttpStatusCode.Unauthorized, disabledAgent.status)
            assertTrue(disabledAgent.bodyAsText().contains("ACCOUNT_DISABLED"))
        }

    private fun io.ktor.client.request.HttpRequestBuilder.bearer(token: String) {
        header(HttpHeaders.Authorization, "Bearer $token")
    }
}
