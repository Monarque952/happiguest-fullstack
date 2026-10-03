package com.happiguest.backend.checkins

import com.happiguest.backend.common.Role
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.security.MessageDigest
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@Testcontainers
class AccessRefusalHistoryPostgresTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `history returns refusal fingerprint without raw qr value`() {
        val database = database()
        database.connect()
        try {
            val agentId = UUID.randomUUID()
            val eventId = UUID.randomUUID()
            val organizationId = UUID.randomUUID()
            database.transaction {
                insertUser(agentId)
                insertOrganization(organizationId)
                insertEvent(eventId, organizationId)
                insertRefusal(agentId, eventId, "opaque-raw-qr-value")
            }
            val result = CheckInService(database).refusalHistory(agentId, Role.AGENT, 0, 20, eventId)
            assertEquals(1, result.size)
            assertEquals("Unknown QR", result.single().reason)
            assertFalse(result.single().qrFingerprint == "opaque-raw-qr-value")
            assertEquals(64, result.single().qrFingerprint?.length)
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
        prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, 'Refusal Agent', 'hash', 'AGENT')").use {
            it.setObject(1, id)
            it.setString(2, "refusal-$id")
            it.executeUpdate()
        }
    }

    private fun java.sql.Connection.insertOrganization(id: UUID) {
        prepareStatement("INSERT INTO organizations(id, name, slug) VALUES (?, 'Refusal Org', ?)").use {
            it.setObject(1, id)
            it.setString(2, "refusal-$id")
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
            it.setString(3, "Refusal Event $id")
            it.executeUpdate()
        }
    }

    private fun java.sql.Connection.insertRefusal(
        agentId: UUID,
        eventId: UUID,
        qrValue: String,
    ) {
        val fingerprint = MessageDigest.getInstance("SHA-256").digest(qrValue.toByteArray()).joinToString("") { "%02x".format(it) }
        prepareStatement("INSERT INTO access_refusals(id, reason, agent_user_id, qr_fingerprint, event_id) VALUES (?, 'Unknown QR', ?, ?, ?)").use {
            it.setObject(1, UUID.randomUUID())
            it.setObject(2, agentId)
            it.setString(3, fingerprint)
            it.setObject(4, eventId)
            it.executeUpdate()
        }
    }
}
