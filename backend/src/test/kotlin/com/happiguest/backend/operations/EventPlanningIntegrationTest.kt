package com.happiguest.backend.operations

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.CurrentUser
import com.happiguest.backend.common.Role
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@Testcontainers
class EventPlanningIntegrationTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `accepted delegation manages only the delegated organization and expires by revocation`() {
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
            val ownerId = UUID.randomUUID()
            val delegateId = UUID.randomUUID()
            val outsiderId = UUID.randomUUID()
            val organizationId = UUID.randomUUID()
            val otherOrganizationId = UUID.randomUUID()
            val eventId = UUID.randomUUID()
            database.transaction {
                prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, ?, 'hash', 'AGENT'), (?, ?, ?, 'hash', 'AGENT'), (?, ?, ?, 'hash', 'AGENT')").use {
                    it.setObject(1, ownerId)
                    it.setString(2, "planning-owner")
                    it.setString(3, "Owner")
                    it.setObject(4, delegateId)
                    it.setString(5, "planning-delegate")
                    it.setString(6, "Delegate")
                    it.setObject(7, outsiderId)
                    it.setString(8, "planning-outsider")
                    it.setString(9, "Outsider")
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO organizations(id, name, slug) VALUES (?, 'Planning Org', 'planning-org'), (?, 'Other Org', 'other-org')").use {
                    it.setObject(1, organizationId)
                    it.setObject(2, otherOrganizationId)
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO organization_owners(organization_id, user_id) VALUES (?, ?)").use {
                    it.setObject(1, organizationId)
                    it.setObject(2, ownerId)
                    it.executeUpdate()
                    it.setObject(1, otherOrganizationId)
                    it.setObject(2, ownerId)
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO events(id, organization_id, name, time_zone, event_type) VALUES (?, ?, 'Planning Event', 'Africa/Lubumbashi', 'PRIVATE')").use {
                    it.setObject(1, eventId)
                    it.setObject(2, organizationId)
                    it.executeUpdate()
                }
            }
            val owner = CurrentUser(ownerId, "planning-owner", "Owner", Role.AGENT, false)
            val delegate = CurrentUser(delegateId, "planning-delegate", "Delegate", Role.AGENT, false)
            val outsider = CurrentUser(outsiderId, "planning-outsider", "Outsider", Role.AGENT, false)
            val service = EventPlanningService(database)
            val delegation = service.createDelegation(organizationId, CreateDelegationRequest(delegateId.toString(), expiresAt = Instant.now().plus(2, ChronoUnit.DAYS).toString()), owner, "delegation")
            assertEquals(DelegationStatus.PENDING, delegation.status)
            service.acceptDelegation(UUID.fromString(delegation.id), delegate, "accept")
            assertFailsWith<ApiException> {
                service.createDelegation(organizationId, CreateDelegationRequest(outsiderId.toString(), expiresAt = Instant.now().plus(2, ChronoUnit.DAYS).toString()), delegate, "nested-delegation")
            }
            val venue = service.createVenue(organizationId, VenueRequest("Salle principale", city = "Kolwezi"), delegate, "venue")
            val session = service.createSession(eventId, SessionRequest(venue.id, "Accueil", "2026-10-31T14:00:00Z", "2026-10-31T15:00:00Z"), delegate, "session")
            assertEquals(SessionStatus.SCHEDULED, session.status)
            assertFailsWith<ApiException> { service.listSessions(eventId, outsider) }
            assertFailsWith<ApiException> {
                service.createSession(eventId, SessionRequest(UUID.randomUUID().toString(), "Bad venue", "2026-10-31T14:00:00Z", "2026-10-31T15:00:00Z"), delegate, "bad-venue")
            }
            val otherVenue = service.createVenue(otherOrganizationId, VenueRequest("Other room"), owner, "other-venue")
            assertFailsWith<ApiException> {
                service.createSession(eventId, SessionRequest(otherVenue.id, "Cross tenant", "2026-10-31T14:00:00Z", "2026-10-31T15:00:00Z"), delegate, "cross-tenant")
            }
            val revoked = service.revokeDelegation(UUID.fromString(delegation.id), owner, "revoke")
            assertEquals(DelegationStatus.REVOKED, revoked.status)
            assertFailsWith<ApiException> { service.createVenue(organizationId, VenueRequest("After revoke"), delegate, "after-revoke") }
        } finally {
            database.close()
        }
    }
}
