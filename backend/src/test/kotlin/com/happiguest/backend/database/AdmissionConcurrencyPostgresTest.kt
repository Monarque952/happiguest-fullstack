package com.happiguest.backend.database

import com.happiguest.backend.checkins.CheckInRequest
import com.happiguest.backend.checkins.CheckInService
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.config.AppConfig
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import kotlin.test.Test
import kotlin.test.assertEquals

@Testcontainers
class AdmissionConcurrencyPostgresTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `concurrent admissions respect capacity and declined RSVP`() {
        val database =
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
        database.connect()
        val actor = UUID.randomUUID()
        try {
            database.transaction {
                prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, 'Agent', 'hash', 'AGENT')").use {
                    it.setObject(1, actor)
                    it.setString(2, "agent-$actor")
                    it.executeUpdate()
                }
            }
            val service = CheckInService(database)
            for (workers in listOf(2, 10, 50)) {
                val invitation = UUID.randomUUID()
                database.transaction {
                    prepareStatement("INSERT INTO invitations(id, qr_value, display_name, type, capacity, status) VALUES (?, ?, 'Test', 'GROUP', 2, 'ACTIVE')").use {
                        it.setObject(1, invitation)
                        it.setString(2, invitation.toString())
                        it.executeUpdate()
                    }
                }
                val pool = Executors.newFixedThreadPool(workers)
                val start = CountDownLatch(1)
                try {
                    val tasks =
                        (1..workers).map { index ->
                            pool.submit<Boolean> {
                                start.await()
                                try {
                                    service.checkIn(CheckInRequest(invitation.toString(), 1, clientRequestId = "$invitation-$index"), actor, "concurrent")
                                    true
                                } catch (_: ApiException) {
                                    false
                                }
                            }
                        }
                    start.countDown()
                    assertEquals(2.coerceAtMost(workers), tasks.count { it.get() })
                } finally {
                    pool.shutdownNow()
                }
            }
            val declined = UUID.randomUUID()
            database.transaction {
                prepareStatement("INSERT INTO invitations(id, qr_value, display_name, type, capacity, status) VALUES (?, ?, 'Declined', 'SINGLE', 1, 'ACTIVE')").use {
                    it.setObject(1, declined)
                    it.setString(2, declined.toString())
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO invitation_rsvp(invitation_id, status) VALUES (?, 'DECLINED')").use {
                    it.setObject(1, declined)
                    it.executeUpdate()
                }
            }
            val failure = runCatching { service.checkIn(CheckInRequest(declined.toString(), 1), actor, "declined") }.exceptionOrNull() as ApiException
            assertEquals(409, failure.status)
            val partial = UUID.randomUUID()
            database.transaction {
                prepareStatement("INSERT INTO invitations(id, qr_value, display_name, type, capacity, status) VALUES (?, ?, 'Partial', 'GROUP', 4, 'ACTIVE')").use {
                    it.setObject(1, partial)
                    it.setString(2, partial.toString())
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO invitation_rsvp(invitation_id, status, confirmed_guest_ids) VALUES (?, 'ACCEPTED', '[\"one\",\"two\"]'::jsonb)").use {
                    it.setObject(1, partial)
                    it.executeUpdate()
                }
            }
            service.checkIn(CheckInRequest(partial.toString(), 1), actor, "partial")
            val excess = runCatching { service.checkIn(CheckInRequest(partial.toString(), 2), actor, "excess") }.exceptionOrNull() as ApiException
            assertEquals(409, excess.status)
            service.checkIn(CheckInRequest(partial.toString(), 1), actor, "remaining")
        } finally {
            database.close()
        }
    }
}
