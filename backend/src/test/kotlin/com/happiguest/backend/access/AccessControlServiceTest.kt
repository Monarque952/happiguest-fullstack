package com.happiguest.backend.access

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.unifiedqr.UnifiedQrCrypto
import com.happiguest.backend.unifiedqr.UnifiedQrService
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.time.Instant
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@Testcontainers
class AccessControlServiceTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `UQR resolution is bound to the event and rejects rotated credentials`() {
        val config =
            AppConfig.fromEnvironment(
                mapOf(
                    "DATABASE_URL" to postgres.jdbcUrl,
                    "DATABASE_USER" to postgres.username,
                    "DATABASE_PASSWORD" to postgres.password,
                    "JWT_SECRET" to "12345678901234567890123456789012",
                    "GUEST_WEB_ORIGIN" to "https://invite.happinesskolwezi.com",
                ),
            )
        val database = DatabaseFactory(config)
        database.connect()
        try {
            val organizationId = UUID.randomUUID()
            val eventId = UUID.randomUUID()
            val userId = UUID.randomUUID()
            val invitationId = UUID.randomUUID()
            database.transaction {
                prepareStatement("INSERT INTO organizations(id,name,slug) VALUES (?,?,?)").use {
                    it.setObject(1, organizationId)
                    it.setString(2, "Access test")
                    it.setString(3, "access-test-${organizationId.toString().take(8)}")
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO users(id,username,display_name,password_hash,role) VALUES (?,?,?,?,?)").use {
                    it.setObject(1, userId)
                    it.setString(2, "access-test-${userId.toString().take(8)}")
                    it.setString(3, "Access test")
                    it.setString(4, "not-used")
                    it.setString(5, "ADMIN")
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO events(id,organization_id,name,status,starts_at,ends_at) VALUES (?,?,?,?,?,?)").use {
                    it.setObject(1, eventId)
                    it.setObject(2, organizationId)
                    it.setString(3, "Access event")
                    it.setString(4, "ACTIVE")
                    it.setObject(5, java.sql.Timestamp.from(Instant.now().minusSeconds(3600)))
                    it.setObject(6, java.sql.Timestamp.from(Instant.now().plusSeconds(3600)))
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO invitations(id,qr_value,display_name,type,capacity,status,event_id) VALUES (?,?,?,?,?,?,?)").use {
                    it.setObject(1, invitationId)
                    it.setString(2, "legacy-access-$invitationId")
                    it.setString(3, "Access invitation")
                    it.setString(4, "SINGLE")
                    it.setInt(5, 1)
                    it.setString(6, "ACTIVE")
                    it.setObject(7, eventId)
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO access_entitlements(id,event_id,invitation_id) VALUES (?,?,?)").use {
                    it.setObject(1, UUID.randomUUID())
                    it.setObject(2, eventId)
                    it.setObject(3, invitationId)
                    it.executeUpdate()
                }
            }
            val qr = UnifiedQrService(database, config.guestWebOrigin, UnifiedQrCrypto(config.unifiedQrEncryptionKey))
            val first = qr.issue(eventId, invitationId, userId, "access-test")
            val access = AccessControlService(database, config.guestWebOrigin)

            assertEquals("ADMIT", access.resolve(eventId, AccessResolveRequest(first.url)).decision)
            assertFailsWith<ApiException> { access.resolve(eventId, AccessResolveRequest(first.url.replace("invite.happinesskolwezi.com", "evil.example"))) }

            qr.issue(eventId, invitationId, userId, "access-test-rotate", rotate = true)
            assertFailsWith<ApiException> { access.resolve(eventId, AccessResolveRequest(first.url)) }
        } finally {
            database.close()
        }
    }
}
