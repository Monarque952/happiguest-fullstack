package com.happiguest.backend.platform

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.memberships.EventPermission
import com.happiguest.backend.memberships.JdbcMembershipService
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.sql.Timestamp
import java.time.Instant
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@Testcontainers
class MembershipServicePostgresTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `only active unexpired membership creates event context access`() {
        val database = database()
        database.connect()
        try {
            val userId = UUID.randomUUID()
            val organizationId = UUID.randomUUID()
            val activeEventId = UUID.randomUUID()
            val expiredEventId = UUID.randomUUID()
            val revokedEventId = UUID.randomUUID()
            database.transaction {
                insertUser(userId)
                insertOrganization(organizationId)
                insertEvent(activeEventId, organizationId, "Active event")
                insertEvent(expiredEventId, organizationId, "Expired event")
                insertEvent(revokedEventId, organizationId, "Revoked event")
                insertMembership(UUID.randomUUID(), activeEventId, userId, "CHECKIN_AGENT")
                insertMembership(UUID.randomUUID(), expiredEventId, userId, "CHECKIN_AGENT", Instant.now().minusSeconds(60))
                insertMembership(UUID.randomUUID(), revokedEventId, userId, "CHECKIN_AGENT", revoked = true)
            }

            val service = JdbcMembershipService(database)
            val active = service.requireActive(userId, activeEventId)
            assertEquals(activeEventId.toString(), active.eventId)
            service.requirePermission(active, EventPermission.CHECK_IN)
            assertFailsWith<ApiException> { service.requireActive(userId, expiredEventId) }
            assertFailsWith<ApiException> { service.requireActive(userId, revokedEventId) }
        } finally {
            database.close()
        }
    }

    private fun database(): DatabaseFactory =
        DatabaseFactory(
            AppConfig.fromEnvironment(
                mapOf(
                    "DATABASE_URL" to postgres.jdbcUrl,
                    "DATABASE_USER" to postgres.username,
                    "DATABASE_PASSWORD" to postgres.password,
                    "JWT_SECRET" to "12345678901234567890123456789012",
                ),
            ),
        )

    private fun java.sql.Connection.insertUser(id: UUID) {
        prepareStatement(
            "INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, 'Membership User', 'hash', 'AGENT')",
        ).use {
            it.setObject(1, id)
            it.setString(2, "membership-$id")
            it.executeUpdate()
        }
    }

    private fun java.sql.Connection.insertOrganization(id: UUID) {
        prepareStatement("INSERT INTO organizations(id, name, slug) VALUES (?, ?, ?)").use {
            it.setObject(1, id)
            it.setString(2, "Membership Org")
            it.setString(3, "membership-$id")
            it.executeUpdate()
        }
    }

    private fun java.sql.Connection.insertEvent(
        id: UUID,
        organizationId: UUID,
        name: String,
    ) {
        prepareStatement("INSERT INTO events(id, organization_id, name, status) VALUES (?, ?, ?, 'ACTIVE')").use {
            it.setObject(1, id)
            it.setObject(2, organizationId)
            it.setString(3, name)
            it.executeUpdate()
        }
    }

    private fun java.sql.Connection.insertMembership(
        id: UUID,
        eventId: UUID,
        userId: UUID,
        role: String,
        expiresAt: Instant? = null,
        revoked: Boolean = false,
    ) {
        prepareStatement(
            "INSERT INTO event_memberships(id, event_id, user_id, role, status, expires_at, revoked_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
        ).use {
            it.setObject(1, id)
            it.setObject(2, eventId)
            it.setObject(3, userId)
            it.setString(4, role)
            it.setString(5, if (revoked) "REVOKED" else "ACTIVE")
            it.setTimestamp(6, expiresAt?.let(Timestamp::from))
            it.setTimestamp(7, if (revoked) Timestamp.from(Instant.now()) else null)
            it.executeUpdate()
        }
    }
}
