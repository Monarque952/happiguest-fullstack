package com.happiguest.backend.publicrsvp

import com.happiguest.backend.auth.AuthenticatedUser
import com.happiguest.backend.auth.JwtService
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.module
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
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

    @Test
    fun `guest read without bearer proof is rejected`() =
        testApplication {
            val config = config()
            val database = DatabaseFactory(config)
            database.connect()
            application { module(config, database) }

            val response = client.get("/api/v1/public/invitations/${UUID.randomUUID()}/rsvp")

            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }

    @Test
    fun `guest mutation requires idempotency key before accessing invitation`() =
        testApplication {
            val config = config()
            val database = DatabaseFactory(config)
            database.connect()
            application { module(config, database) }

            val response =
                client.put("/api/v1/public/invitations/${UUID.randomUUID()}/rsvp") {
                    header(HttpHeaders.Authorization, "Bearer any-guest-token")
                    contentType(ContentType.Application.Json)
                    setBody("{\"status\":\"ACCEPTED\"}")
                }

            assertEquals(HttpStatusCode.BadRequest, response.status)
            assertTrue(response.bodyAsText().contains("IDEMPOTENCY_KEY_REQUIRED"))
        }

    @Test
    fun `guest can resolve and submit an idempotent RSVP without operational data`() =
        testApplication {
            val config = config()
            val database = DatabaseFactory(config)
            database.connect()
            val seed = seed(database)
            application { module(config, database) }

            val resolved =
                client.post("/api/v1/public/invitation-links/resolve") {
                    contentType(ContentType.Application.Json)
                    setBody("{\"token\":\"${seed.rawToken}\"}")
                }
            assertEquals(HttpStatusCode.OK, resolved.status)
            val view =
                kotlinx.serialization.json.Json
                    .decodeFromString(PublicInvitationView.serializer(), resolved.bodyAsText())
            assertEquals(seed.guestId.toString(), view.guests.single().id)
            assertTrue(resolved.bodyAsText().contains("Mariage test"))
            assertTrue(resolved.bodyAsText().contains("\"sessions\""))
            assertTrue(!resolved.bodyAsText().contains(seed.qrValue))
            assertTrue(!resolved.bodyAsText().contains("secret note"))

            val payload = "{\"status\":\"ACCEPTED\",\"confirmedGuestIds\":[\"${seed.guestId}\"]}"
            val first =
                client.put("/api/v1/public/invitations/${view.accessId}/rsvp") {
                    header(HttpHeaders.Authorization, "Bearer ${seed.rawToken}")
                    header("Idempotency-Key", "guest-submit-1")
                    contentType(ContentType.Application.Json)
                    setBody(payload)
                }
            assertEquals(HttpStatusCode.OK, first.status)
            val replay =
                client.put("/api/v1/public/invitations/${view.accessId}/rsvp") {
                    header(HttpHeaders.Authorization, "Bearer ${seed.rawToken}")
                    header("Idempotency-Key", "guest-submit-1")
                    contentType(ContentType.Application.Json)
                    setBody(payload)
                }
            assertEquals(HttpStatusCode.OK, replay.status)
            assertEquals(first.bodyAsText(), replay.bodyAsText())

            val read =
                client.get("/api/v1/public/invitations/${view.accessId}/rsvp") {
                    header(HttpHeaders.Authorization, "Bearer ${seed.rawToken}")
                }
            assertEquals(HttpStatusCode.OK, read.status)
            assertTrue(read.bodyAsText().contains("ACCEPTED"))
        }

    @Test
    fun `guest token cannot be used with another access id`() =
        testApplication {
            val config = config()
            val database = DatabaseFactory(config)
            database.connect()
            val first = seed(database)
            val second = seed(database)
            application { module(config, database) }

            val response =
                client.get("/api/v1/public/invitations/${first.accessId}/rsvp") {
                    header(HttpHeaders.Authorization, "Bearer ${second.rawToken}")
                }

            assertEquals(HttpStatusCode.NotFound, response.status)
            assertTrue(response.bodyAsText().contains("INVITATION_LINK_NOT_FOUND"))
        }

    @Test
    fun `guest cannot confirm an unassigned guest or answer after the deadline`() =
        testApplication {
            val config = config()
            val database = DatabaseFactory(config)
            database.connect()
            val seed = seed(database)
            database.transaction {
                prepareStatement("INSERT INTO event_public_settings(event_id, rsvp_deadline) VALUES (?, CURRENT_TIMESTAMP - INTERVAL '1 minute')").use {
                    it.setObject(1, seed.eventId)
                    it.executeUpdate()
                }
            }
            application { module(config, database) }
            val invalidGuest = UUID.randomUUID()
            val response =
                client.put("/api/v1/public/invitations/${seed.accessId}/rsvp") {
                    header(HttpHeaders.Authorization, "Bearer ${seed.rawToken}")
                    header("Idempotency-Key", "deadline-1")
                    contentType(ContentType.Application.Json)
                    setBody("{\"status\":\"ACCEPTED\",\"confirmedGuestIds\":[\"$invalidGuest\"]}")
                }
            assertEquals(HttpStatusCode.BadRequest, response.status)
            assertTrue(response.bodyAsText().contains("INVALID_RSVP"))
            val deadlineResponse =
                client.put("/api/v1/public/invitations/${seed.accessId}/rsvp") {
                    header(HttpHeaders.Authorization, "Bearer ${seed.rawToken}")
                    header("Idempotency-Key", "deadline-2")
                    contentType(ContentType.Application.Json)
                    setBody("{\"status\":\"ACCEPTED\",\"confirmedGuestIds\":[\"${seed.guestId}\"]}")
                }
            assertEquals(HttpStatusCode.Conflict, deadlineResponse.status)
            assertTrue(deadlineResponse.bodyAsText().contains("RSVP_DEADLINE_PASSED"))
            val resolvedAfterDeadline =
                client.post("/api/v1/public/invitation-links/resolve") {
                    contentType(ContentType.Application.Json)
                    setBody("{\"token\":\"${seed.rawToken}\"}")
                }
            assertEquals(HttpStatusCode.OK, resolvedAfterDeadline.status)
            assertTrue(resolvedAfterDeadline.bodyAsText().contains("\"rsvpClosed\":true"))
        }

    @Test
    fun `guest projection includes only sessions assigned to the invitation entitlement`() =
        testApplication {
            val config = config()
            val database = DatabaseFactory(config)
            database.connect()
            val seed = seed(database)
            val sessionId = UUID.randomUUID()
            database.transaction {
                prepareStatement("INSERT INTO event_sessions(id, organization_id, event_id, name, starts_at, ends_at) VALUES (?, ?, ?, 'Cérémonie', CURRENT_TIMESTAMP + INTERVAL '1 hour', CURRENT_TIMESTAMP + INTERVAL '3 hours')").use {
                    it.setObject(1, sessionId)
                    it.setObject(2, seed.organizationId)
                    it.setObject(3, seed.eventId)
                    it.executeUpdate()
                }
                val entitlementId = UUID.randomUUID()
                prepareStatement("INSERT INTO access_entitlements(id, event_id, invitation_id) VALUES (?, ?, ?)").use {
                    it.setObject(1, entitlementId)
                    it.setObject(2, seed.eventId)
                    it.setObject(3, seed.invitationId)
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO access_entitlement_sessions(entitlement_id, session_id) VALUES (?, ?)").use {
                    it.setObject(1, entitlementId)
                    it.setObject(2, sessionId)
                    it.executeUpdate()
                }
            }
            application { module(config, database) }
            val response =
                client.post("/api/v1/public/invitation-links/resolve") {
                    contentType(ContentType.Application.Json)
                    setBody("{\"token\":\"${seed.rawToken}\"}")
                }
            assertEquals(HttpStatusCode.OK, response.status)
            val view =
                kotlinx.serialization.json.Json
                    .decodeFromString(PublicInvitationView.serializer(), response.bodyAsText())
            assertEquals(listOf(sessionId.toString()), view.sessions.map { it.id })
            assertEquals("Cérémonie", view.sessions.single().name)
        }

    @Test
    fun `cancelled invitation cannot be resolved`() =
        testApplication {
            val config = config()
            val database = DatabaseFactory(config)
            database.connect()
            val seed = seed(database)
            database.transaction {
                prepareStatement("UPDATE invitations SET status = 'CANCELLED' WHERE id = ?").use {
                    it.setObject(1, seed.invitationId)
                    it.executeUpdate()
                }
            }
            application { module(config, database) }
            val response =
                client.post("/api/v1/public/invitation-links/resolve") {
                    contentType(ContentType.Application.Json)
                    setBody("{\"token\":\"${seed.rawToken}\"}")
                }
            assertEquals(HttpStatusCode.NotFound, response.status)
        }

    @Test
    fun `same idempotency key cannot represent two RSVP payloads`() =
        testApplication {
            val config = config()
            val database = DatabaseFactory(config)
            database.connect()
            val seed = seed(database)
            application { module(config, database) }

            suspend fun submit(payload: String) =
                client.put("/api/v1/public/invitations/${seed.accessId}/rsvp") {
                    header(HttpHeaders.Authorization, "Bearer ${seed.rawToken}")
                    header("Idempotency-Key", "same-key")
                    contentType(ContentType.Application.Json)
                    setBody(payload)
                }
            assertEquals(HttpStatusCode.OK, submit("{\"status\":\"ACCEPTED\",\"confirmedGuestIds\":[\"${seed.guestId}\"]}").status)
            val conflict = submit("{\"status\":\"DECLINED\"}")
            assertEquals(HttpStatusCode.Conflict, conflict.status)
            assertTrue(conflict.bodyAsText().contains("IDEMPOTENCY_CONFLICT"))
        }

    @Test
    fun `organizer can configure public settings rotate a guest link and read RSVP summary`() =
        testApplication {
            val config = config()
            val database = DatabaseFactory(config)
            database.connect()
            val seed = seed(database)
            val adminId = UUID.randomUUID()
            database.transaction {
                prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, 'Admin test', 'hash', 'ADMIN')").use {
                    it.setObject(1, adminId)
                    it.setString(2, "admin-$adminId")
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO event_memberships(id, event_id, user_id, role, status) VALUES (?, ?, ?, 'PLATFORM_ADMIN', 'ACTIVE')").use {
                    it.setObject(1, UUID.randomUUID())
                    it.setObject(2, seed.eventId)
                    it.setObject(3, adminId)
                    it.executeUpdate()
                }
            }
            val adminToken = JwtService(config).createAccessToken(AuthenticatedUser(adminId.toString(), "admin", "ADMIN")).first
            application { module(config, database) }
            val settings =
                client.patch("/api/v1/events/${seed.eventId}/public-settings") {
                    header(HttpHeaders.Authorization, "Bearer $adminToken")
                    contentType(ContentType.Application.Json)
                    setBody("{\"publicTitle\":\"Notre événement\",\"venue\":\"Kolwezi\"}")
                }
            assertEquals(HttpStatusCode.OK, settings.status)
            assertTrue(settings.bodyAsText().contains("Notre événement"))
            val link =
                client.post("/api/v1/events/${seed.eventId}/invitations/${seed.invitationId}/guest-link") {
                    header(HttpHeaders.Authorization, "Bearer $adminToken")
                }
            assertEquals(HttpStatusCode.OK, link.status)
            assertTrue(link.bodyAsText().contains("https://invite.happinesskolwezi.com/i/"))
            assertTrue(!link.bodyAsText().contains(seed.qrValue))
            val summary =
                client.get("/api/v1/events/${seed.eventId}/rsvp-summary") {
                    header(HttpHeaders.Authorization, "Bearer $adminToken")
                }
            assertEquals(HttpStatusCode.OK, summary.status)
            assertTrue(summary.bodyAsText().contains("invitationsTotal"))
        }

    private fun config() =
        AppConfig.fromEnvironment(
            mapOf(
                "DATABASE_URL" to postgres.jdbcUrl,
                "DATABASE_USER" to postgres.username,
                "DATABASE_PASSWORD" to postgres.password,
                "JWT_SECRET" to "12345678901234567890123456789012",
                "CORS_ALLOWED_ORIGINS" to "https://invite.happinesskolwezi.com",
            ),
        )

    private fun seed(database: DatabaseFactory): Seed =
        database.transaction {
            val organizationId = UUID.randomUUID()
            val eventId = UUID.randomUUID()
            val invitationId = UUID.randomUUID()
            val guestId = UUID.randomUUID()
            val qrValue = "qr-${UUID.randomUUID()}"
            prepareStatement("INSERT INTO organizations(id, name, slug) VALUES (?, 'Test org', ?)").use {
                it.setObject(1, organizationId)
                it.setString(2, "test-$organizationId")
                it.executeUpdate()
            }
            prepareStatement("INSERT INTO events(id, organization_id, name, status) VALUES (?, ?, 'Mariage test', 'ACTIVE')").use {
                it.setObject(1, eventId)
                it.setObject(2, organizationId)
                it.executeUpdate()
            }
            prepareStatement("INSERT INTO invitations(id, qr_value, display_name, type, capacity, status, phone, notes, event_id) VALUES (?, ?, 'Famille test', 'SINGLE', 1, 'ACTIVE', '+243000000', 'secret note', ?)").use {
                it.setObject(1, invitationId)
                it.setString(2, qrValue)
                it.setObject(3, eventId)
                it.executeUpdate()
            }
            prepareStatement("INSERT INTO guests(id, invitation_id, name) VALUES (?, ?, 'Invité test')").use {
                it.setObject(1, guestId)
                it.setObject(2, invitationId)
                it.executeUpdate()
            }
            val access = PublicRsvpRepository().createAccess(this, invitationId)
            Seed(organizationId, eventId, invitationId, guestId, qrValue, access.accessId, access.rawToken)
        }

    private data class Seed(
        val organizationId: UUID,
        val eventId: UUID,
        val invitationId: UUID,
        val guestId: UUID,
        val qrValue: String,
        val accessId: UUID,
        val rawToken: String,
    )
}
