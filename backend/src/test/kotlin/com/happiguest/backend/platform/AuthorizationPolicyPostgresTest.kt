package com.happiguest.backend.platform

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.AuthorizationService
import com.happiguest.backend.common.CurrentUser
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.common.Role
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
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
class AuthorizationPolicyPostgresTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `archived event returns an explicit non operational denial`() {
        val database = database()
        database.connect()
        try {
            val userId = UUID.randomUUID()
            val organizationId = UUID.randomUUID()
            val eventId = UUID.randomUUID()
            database.transaction {
                insertUser(userId, "archived-admin", "ADMIN")
                insertOrganization(organizationId)
                insertEvent(eventId, organizationId, "ARCHIVED")
                insertMembership(eventId, userId, "PLATFORM_ADMIN")
            }

            val exception =
                assertFailsWith<ApiException> {
                    AuthorizationService(database).requireEventContext(testUser(userId), eventId)
                }

            assertEquals(ErrorCode.EVENT_NOT_OPERATIONAL, exception.code)
            assertEquals(403, exception.status)
        } finally {
            database.close()
        }
    }

    @Test
    fun `expired membership returns an explicit membership denial`() {
        val database = database()
        database.connect()
        try {
            val userId = UUID.randomUUID()
            val organizationId = UUID.randomUUID()
            val eventId = UUID.randomUUID()
            database.transaction {
                insertUser(userId, "expired-agent", "AGENT")
                insertOrganization(organizationId)
                insertEvent(eventId, organizationId, "ACTIVE")
                insertMembership(eventId, userId, "CHECKIN_AGENT", Instant.now().minusSeconds(60))
            }

            val exception =
                assertFailsWith<ApiException> {
                    AuthorizationService(database).requireEventContext(testUser(userId), eventId)
                }

            assertEquals(ErrorCode.EVENT_MEMBERSHIP_EXPIRED, exception.code)
            assertEquals(403, exception.status)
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

    private fun java.sql.Connection.insertUser(
        id: UUID,
        username: String,
        role: String,
    ) {
        prepareStatement(
            "INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, ?, 'hash', ?)",
        ).use {
            it.setObject(1, id)
            it.setString(2, username)
            it.setString(3, username)
            it.setString(4, role)
            it.executeUpdate()
        }
    }

    private fun java.sql.Connection.insertOrganization(id: UUID) {
        prepareStatement("INSERT INTO organizations(id, name, slug) VALUES (?, ?, ?)").use {
            it.setObject(1, id)
            it.setString(2, "Authorization Test Organization")
            it.setString(3, "authorization-$id")
            it.executeUpdate()
        }
    }

    private fun java.sql.Connection.insertEvent(
        id: UUID,
        organizationId: UUID,
        status: String,
    ) {
        prepareStatement("INSERT INTO events(id, organization_id, name, status) VALUES (?, ?, ?, 'ACTIVE')").use {
            it.setObject(1, id)
            it.setObject(2, organizationId)
            it.setString(3, "Authorization Test Event")
            it.executeUpdate()
        }
        if (status == "ARCHIVED") {
            prepareStatement("UPDATE events SET status = 'ARCHIVED', archived_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setObject(1, id)
                it.executeUpdate()
            }
        }
    }

    private fun java.sql.Connection.insertMembership(
        eventId: UUID,
        userId: UUID,
        role: String,
        expiresAt: Instant? = null,
    ) {
        prepareStatement(
            "INSERT INTO event_memberships(id, event_id, user_id, role, status, expires_at) VALUES (?, ?, ?, ?, 'ACTIVE', ?)",
        ).use {
            it.setObject(1, UUID.randomUUID())
            it.setObject(2, eventId)
            it.setObject(3, userId)
            it.setString(4, role)
            it.setTimestamp(5, expiresAt?.let(Timestamp::from))
            it.executeUpdate()
        }
    }

    private fun testUser(userId: UUID) =
        CurrentUser(
            id = userId,
            username = "policy-user",
            displayName = "Policy User",
            role = Role.AGENT,
            mustChangePassword = false,
        )
}
