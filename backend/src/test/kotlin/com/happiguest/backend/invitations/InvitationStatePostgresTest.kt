package com.happiguest.backend.invitations

import com.happiguest.backend.checkins.CheckInService
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

@Testcontainers
class InvitationStatePostgresTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `state commands and capacity updates preserve the invitation state machine`() {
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
        val actor = UUID.randomUUID()
        val partial = UUID.randomUUID()
        val used = UUID.randomUUID()
        val empty = UUID.randomUUID()
        val cancelled = UUID.randomUUID()
        val capacityUpdate = UUID.randomUUID()
        val blockedReverse = UUID.randomUUID()
        val cancelledReverse = UUID.randomUUID()
        val reversePartialCheckIn = UUID.randomUUID()
        val reverseCancelledCheckIn = UUID.randomUUID()
        try {
            database.transaction {
                prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, 'state-admin', 'State Admin', 'hash', 'ADMIN')").use { statement ->
                    statement.setObject(1, actor)
                    statement.executeUpdate()
                }
                val rows =
                    listOf(
                        partial to "BLOCKED",
                        used to "BLOCKED",
                        empty to "BLOCKED",
                        cancelled to "CANCELLED",
                        capacityUpdate to "PARTIALLY_USED",
                        blockedReverse to "BLOCKED",
                        cancelledReverse to "CANCELLED",
                    )
                prepareStatement("INSERT INTO invitations(id, qr_value, display_name, type, capacity, admitted_count, status) VALUES (?, ?, ?, 'GROUP', ?, ?, ?)").use { statement ->
                    rows.forEach { (id, status) ->
                        statement.setObject(1, id)
                        statement.setString(2, "state-$id")
                        statement.setString(3, "State $id")
                        statement.setInt(4, if (id == used) 2 else 2)
                        statement.setInt(
                            5,
                            when (id) {
                                partial, capacityUpdate, blockedReverse, cancelledReverse -> 1
                                used -> 2
                                else -> 0
                            },
                        )
                        statement.setString(6, status)
                        statement.executeUpdate()
                    }
                }
                prepareStatement("INSERT INTO check_ins(id, invitation_id, persons_count, agent_user_id, client_request_id) VALUES (?, ?, 1, ?, ?), (?, ?, 1, ?, ?)").use { statement ->
                    statement.setObject(1, reversePartialCheckIn)
                    statement.setObject(2, blockedReverse)
                    statement.setObject(3, actor)
                    statement.setString(4, "blocked-reverse")
                    statement.setObject(5, reverseCancelledCheckIn)
                    statement.setObject(6, cancelledReverse)
                    statement.setObject(7, actor)
                    statement.setString(8, "cancelled-reverse")
                    statement.executeUpdate()
                }
            }

            val service = InvitationService(database)
            assertEquals("PARTIALLY_USED", service.changeStatus(partial, "UNBLOCK", null, actor, "partial-unblock").status)
            assertEquals("USED", service.changeStatus(used, "UNBLOCK", null, actor, "used-unblock").status)
            assertEquals("ACTIVE", service.changeStatus(empty, "UNBLOCK", null, actor, "empty-unblock").status)
            assertEquals("USED", service.update(capacityUpdate, UpdateInvitationRequest("Capacity", "GROUP", 1), actor, "capacity-update").status)
            assertEquals(ErrorCode.CONFLICT, runCatching { service.changeStatus(cancelled, "BLOCKED", null, actor, "cancel-block") }.exceptionOrNull().let { (it as ApiException).code })
            assertEquals(ErrorCode.CONFLICT, runCatching { service.changeStatus(cancelled, "UNBLOCK", null, actor, "cancel-unblock") }.exceptionOrNull().let { (it as ApiException).code })

            val checkInService = CheckInService(database)
            checkInService.reverse(reversePartialCheckIn, "correction", actor, "blocked-reverse")
            checkInService.reverse(reverseCancelledCheckIn, "correction", actor, "cancelled-reverse")
            assertEquals(ErrorCode.CONFLICT, runCatching { checkInService.reverse(reversePartialCheckIn, "again", actor, "double-reverse") }.exceptionOrNull().let { (it as ApiException).code })
            database.dataSource.connection.use { connection ->
                connection.prepareStatement("SELECT id, admitted_count, status FROM invitations WHERE id IN (?, ?) ORDER BY id").use { statement ->
                    statement.setObject(1, blockedReverse)
                    statement.setObject(2, cancelledReverse)
                    statement.executeQuery().use { rows ->
                        repeat(2) {
                            rows.next()
                            assertEquals(0, rows.getInt("admitted_count"))
                            assertEquals(if (rows.getObject("id", UUID::class.java) == blockedReverse) "BLOCKED" else "CANCELLED", rows.getString("status"))
                        }
                    }
                }
            }
        } finally {
            database.close()
        }
    }
}
