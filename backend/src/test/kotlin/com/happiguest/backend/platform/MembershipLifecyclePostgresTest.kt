package com.happiguest.backend.platform

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.CurrentUser
import com.happiguest.backend.common.Role
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.memberships.JdbcMembershipService
import com.happiguest.backend.memberships.MembershipStatus
import com.happiguest.backend.memberships.UpdateEventMembershipRequest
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
class MembershipLifecyclePostgresTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `manager can update and restore membership without duplication`() {
        val database = database()
        database.connect()
        try {
            val organizationId = UUID.randomUUID()
            val eventId = UUID.randomUUID()
            val managerId = UUID.randomUUID()
            val memberId = UUID.randomUUID()
            database.transaction {
                insertUser(managerId, "manager")
                insertUser(memberId, "member")
                insertOrganization(organizationId)
                insertEvent(eventId, organizationId)
                insertMembership(UUID.randomUUID(), eventId, managerId, "EVENT_OWNER")
                insertMembership(UUID.randomUUID(), eventId, memberId, "CHECKIN_AGENT", revoked = true)
            }
            val service = JdbcMembershipService(database)
            val manager = CurrentUser(managerId, "manager", "Manager", Role.ADMIN, false)
            val current = service.listForEvent(eventId, manager).single { it.userId == memberId.toString() }
            val updated = service.update(eventId, current.idAsUuid(), UpdateEventMembershipRequest("SUPERVISOR", Instant.now().plusSeconds(3600).toString()), manager, "test-membership-update")
            assertEquals("SUPERVISOR", updated.role)
            assertEquals(MembershipStatus.REVOKED, updated.status)

            val restored = service.restore(eventId, current.idAsUuid(), manager, "test-membership-restore")
            assertEquals(MembershipStatus.ACTIVE, restored.status)
            assertEquals("SUPERVISOR", restored.role)
            assertEquals(1, service.listForEvent(eventId, manager).count { it.userId == memberId.toString() })
        } finally {
            database.close()
        }
    }

    @Test
    fun `platform admin provisions explicit membership without implicit business access`() {
        val database = database()
        database.connect()
        try {
            val organizationId = UUID.randomUUID()
            val eventId = UUID.randomUUID()
            val adminId = UUID.randomUUID()
            database.transaction {
                insertUser(adminId, "bootstrap-$adminId")
                insertOrganization(organizationId)
                insertEvent(eventId, organizationId)
            }
            val service = JdbcMembershipService(database)
            val admin = CurrentUser(adminId, "bootstrap", "Admin", Role.ADMIN, false)
            assertFailsWith<ApiException> { service.requireActive(adminId, eventId) }
            assertFailsWith<ApiException> { service.listForEvent(eventId, admin) }
            service.create(eventId, adminId, "EVENT_OWNER", null, admin, "bootstrap-test")
            assertEquals("EVENT_OWNER", service.requireActive(adminId, eventId).role)
            database.transaction {
                prepareStatement("SELECT count(*) FROM audit_logs WHERE event_id = ? AND action = 'MEMBERSHIP_CREATED' AND request_id = 'bootstrap-test'").use {
                    it.setObject(1, eventId)
                    it.executeQuery().use { rows ->
                        rows.next()
                        assertEquals(1, rows.getInt(1))
                    }
                }
            }
        } finally {
            database.close()
        }
    }

    @Test
    fun `manager cannot revoke or update own membership`() {
        val database = database()
        database.connect()
        try {
            val organizationId = UUID.randomUUID()
            val eventId = UUID.randomUUID()
            val managerId = UUID.randomUUID()
            val membershipId = UUID.randomUUID()
            database.transaction {
                insertUser(managerId, "manager-self")
                insertOrganization(organizationId)
                insertEvent(eventId, organizationId)
                insertMembership(membershipId, eventId, managerId, "EVENT_OWNER")
            }
            val service = JdbcMembershipService(database)
            val manager = CurrentUser(managerId, "manager-self", "Manager", Role.ADMIN, false)
            assertFailsWith<ApiException> { service.revoke(eventId, membershipId, manager) }
            assertFailsWith<ApiException> { service.update(eventId, membershipId, UpdateEventMembershipRequest("AGENT", null), manager, "test-own-update") }
        } finally {
            database.close()
        }
    }

    private fun com.happiguest.backend.memberships.EventMembership.idAsUuid() = UUID.fromString(id)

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

    private fun java.sql.Connection.insertUser(
        id: UUID,
        username: String,
    ) {
        prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, ?, 'hash', 'AGENT')").use {
            it.setObject(1, id)
            it.setString(2, username)
            it.setString(3, username)
            it.executeUpdate()
        }
    }

    private fun java.sql.Connection.insertOrganization(id: UUID) {
        prepareStatement("INSERT INTO organizations(id, name, slug) VALUES (?, 'Membership Lifecycle Org', ?)").use {
            it.setObject(1, id)
            it.setString(2, "membership-lifecycle-$id")
            it.executeUpdate()
        }
    }

    private fun java.sql.Connection.insertEvent(
        id: UUID,
        organizationId: UUID,
    ) {
        prepareStatement("INSERT INTO events(id, organization_id, name, status) VALUES (?, ?, ?, 'ACTIVE')").use {
            it.setObject(1, id)
            it.setObject(2, organizationId)
            it.setString(3, "Membership Event $id")
            it.executeUpdate()
        }
    }

    private fun java.sql.Connection.insertMembership(
        id: UUID,
        eventId: UUID,
        userId: UUID,
        role: String,
        revoked: Boolean = false,
    ) {
        prepareStatement("INSERT INTO event_memberships(id, event_id, user_id, role, status, revoked_at) VALUES (?, ?, ?, ?, ?, ?)").use {
            it.setObject(1, id)
            it.setObject(2, eventId)
            it.setObject(3, userId)
            it.setString(4, role)
            it.setString(5, if (revoked) "REVOKED" else "ACTIVE")
            it.setTimestamp(6, if (revoked) Timestamp.from(Instant.now()) else null)
            it.executeUpdate()
        }
    }
}
