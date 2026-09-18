package com.happiguest.backend.database

import com.happiguest.backend.checkins.CheckInRequest
import com.happiguest.backend.checkins.CheckInResponse
import com.happiguest.backend.checkins.CheckInService
import com.happiguest.backend.checkins.RefusalRequest
import com.happiguest.backend.checkins.RefusalResponse
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.invitations.GuestInput
import com.happiguest.backend.invitations.InvitationService
import com.happiguest.backend.invitations.UpdateInvitationRequest
import com.happiguest.backend.tables.TableService
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.sql.SQLException
import java.util.UUID
import java.util.concurrent.Executors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@Testcontainers
class FlywayPostgresTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `flyway creates authoritative schema and postgres protects qr and capacity invariants`() {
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
            database.dataSource.connection.use { connection ->
                connection.createStatement().use { statement ->
                    statement
                        .executeQuery(
                            "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name IN ('users', 'invitations', 'check_ins', 'audit_logs')",
                        ).use { rows ->
                            rows.next()
                            assertEquals(4, rows.getInt(1))
                        }
                }
                val invitationId = UUID.randomUUID()
                connection
                    .prepareStatement(
                        "INSERT INTO invitations(id, qr_value, display_name, type, capacity, status) VALUES (?, ?, ?, 'SINGLE', 1, 'ACTIVE')",
                    ).use { statement ->
                        statement.setObject(1, invitationId)
                        statement.setString(2, "abc")
                        statement.setString(3, "Exact QR")
                        statement.executeUpdate()
                    }
                connection
                    .prepareStatement(
                        "INSERT INTO invitations(id, qr_value, display_name, type, capacity, status) VALUES (?, ?, ?, 'SINGLE', 1, 'ACTIVE')",
                    ).use { statement ->
                        statement.setObject(1, UUID.randomUUID())
                        statement.setString(2, "ABC")
                        statement.setString(3, "Case QR")
                        statement.executeUpdate()
                    }
                assertEquals(
                    2,
                    connection.createStatement().executeQuery("SELECT COUNT(*) FROM invitations WHERE qr_value IN ('abc', 'ABC')").let {
                        it.next()
                        it.getInt(1)
                    },
                )
                assertTrue(
                    runCatching {
                        connection
                            .prepareStatement(
                                "INSERT INTO invitations(id, qr_value, display_name, type, capacity, status) VALUES (?, ?, ?, 'SINGLE', 0, 'ACTIVE')",
                            ).use { statement ->
                                statement.setObject(1, UUID.randomUUID())
                                statement.setString(2, "zero")
                                statement.setString(3, "Invalid")
                                statement.executeUpdate()
                            }
                    }.exceptionOrNull() is SQLException,
                )
            }
        } finally {
            database.close()
        }
    }

    @Test
    fun `concurrent check-ins cannot over-admit`() {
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
        val actorA = UUID.randomUUID()
        val actorB = UUID.randomUUID()
        val invitationId = UUID.randomUUID()
        try {
            database.transaction {
                prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, ?, 'test', 'AGENT'), (?, ?, ?, 'test', 'AGENT')").use { statement ->
                    statement.setObject(1, actorA)
                    statement.setString(2, "agent-a")
                    statement.setString(3, "Agent A")
                    statement.setObject(4, actorB)
                    statement.setString(5, "agent-b")
                    statement.setString(6, "Agent B")
                    statement.executeUpdate()
                }
                prepareStatement("INSERT INTO invitations(id, qr_value, display_name, type, capacity, status) VALUES (?, 'concurrent-qr', 'Concurrent', 'SINGLE', 1, 'ACTIVE')").use { statement ->
                    statement.setObject(1, invitationId)
                    statement.executeUpdate()
                }
            }

            val service = CheckInService(database)
            val pool = Executors.newFixedThreadPool(2)
            try {
                val futures =
                    listOf(actorA to "key-a", actorB to "key-b").map { (actor, key) ->
                        pool.submit<Result<Any>> {
                            runCatching {
                                service.checkIn(
                                    CheckInRequest(invitationId.toString(), 1, clientRequestId = key),
                                    actor,
                                    "concurrency-test",
                                )
                            }
                        }
                    }
                val outcomes = futures.map { it.get() }
                assertEquals(1, outcomes.count { it.isSuccess })
                val failure = outcomes.single { it.isFailure }.exceptionOrNull()
                assertTrue(failure is ApiException)
                assertTrue((failure as ApiException).code.name in setOf("ALREADY_USED", "CAPACITY_EXCEEDED"))
                database.dataSource.connection.use { connection ->
                    connection.createStatement().executeQuery("SELECT admitted_count FROM invitations WHERE id = '$invitationId'").use { rows ->
                        rows.next()
                        assertEquals(1, rows.getInt(1))
                    }
                }
            } finally {
                pool.shutdownNow()
            }

            val replayInvitationId = UUID.randomUUID()
            database.transaction {
                prepareStatement("INSERT INTO invitations(id, qr_value, display_name, type, capacity, status) VALUES (?, 'replay-qr', 'Replay', 'SINGLE', 1, 'ACTIVE')").use { statement ->
                    statement.setObject(1, replayInvitationId)
                    statement.executeUpdate()
                }
            }
            val replayRequest = CheckInRequest(replayInvitationId.toString(), 1, clientRequestId = "replay-key")
            val first = CheckInService(database).checkIn(replayRequest, actorA, "replay-test")
            val replay = CheckInService(database).checkIn(replayRequest, actorA, "replay-test")
            assertEquals(first.checkInId, replay.checkInId)

            val concurrentReplayInvitationId = UUID.randomUUID()
            database.transaction {
                prepareStatement("INSERT INTO invitations(id, qr_value, display_name, type, capacity, status) VALUES (?, 'concurrent-replay-qr', 'Concurrent Replay', 'SINGLE', 1, 'ACTIVE')").use { statement ->
                    statement.setObject(1, concurrentReplayInvitationId)
                    statement.executeUpdate()
                }
            }
            val concurrentRequest = CheckInRequest(concurrentReplayInvitationId.toString(), 1, clientRequestId = "same-key")
            val replayPool = Executors.newFixedThreadPool(2)
            try {
                val replayFutures =
                    List(2) {
                        replayPool.submit<CheckInResponse> { service.checkIn(concurrentRequest, actorA, "same-key-test") }
                    }
                val replayResults = replayFutures.map { it.get() }
                assertEquals(1, replayResults.map { it.checkInId }.toSet().size)
                database.dataSource.connection.use { connection ->
                    connection.prepareStatement("SELECT COUNT(*) FROM check_ins WHERE invitation_id = ?").use { statement ->
                        statement.setObject(1, concurrentReplayInvitationId)
                        statement.executeQuery().use { rows ->
                            rows.next()
                            assertEquals(1, rows.getInt(1))
                        }
                    }
                }
            } finally {
                replayPool.shutdownNow()
            }
            assertEquals(
                ErrorCode.IDEMPOTENCY_CONFLICT,
                runCatching {
                    service.checkIn(concurrentRequest.copy(persons = 2), actorA, "same-key-conflict")
                }.exceptionOrNull().let { (it as ApiException).code },
            )

            val refusal = RefusalRequest(reason = "Unknown QR", qrValue = "opaque-unknown", clientRequestId = "same-refusal-key")
            val refusalPool = Executors.newFixedThreadPool(2)
            try {
                val refusalFutures =
                    List(2) {
                        refusalPool.submit<RefusalResponse> { service.refusal(refusal, actorA, "same-refusal-key-test") }
                    }
                val refusalResults = refusalFutures.map { it.get() }
                assertEquals(1, refusalResults.map { it.refusalId }.toSet().size)
                database.dataSource.connection.use { connection ->
                    connection.prepareStatement("SELECT COUNT(*) FROM access_refusals WHERE agent_user_id = ? AND client_request_id = 'same-refusal-key'").use { statement ->
                        statement.setObject(1, actorA)
                        statement.executeQuery().use { rows ->
                            rows.next()
                            assertEquals(1, rows.getInt(1))
                        }
                    }
                }
            } finally {
                refusalPool.shutdownNow()
            }
        } finally {
            database.close()
        }
    }

    @Test
    fun `guest ownership and assigned table capacity are enforced`() {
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
        val invitationA = UUID.randomUUID()
        val invitationB = UUID.randomUUID()
        val guestA = UUID.randomUUID()
        val guestB = UUID.randomUUID()
        val tableId = UUID.randomUUID()
        try {
            database.transaction {
                prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, ?, 'hash', 'ADMIN')").use { statement ->
                    statement.setObject(1, actor)
                    statement.setString(2, "admin-$actor")
                    statement.setString(3, "Admin")
                    statement.executeUpdate()
                }
                prepareStatement("INSERT INTO event_tables(id, name) VALUES (?, ?)").use { statement ->
                    statement.setObject(1, tableId)
                    statement.setString(2, "Table-$tableId")
                    statement.executeUpdate()
                }
                prepareStatement("INSERT INTO invitations(id, qr_value, display_name, type, capacity, table_id, status) VALUES (?, ?, ?, 'GROUP', ?, ?, 'ACTIVE'), (?, ?, ?, 'GROUP', ?, ?, 'ACTIVE')").use { statement ->
                    statement.setObject(1, invitationA)
                    statement.setString(2, "ownership-$invitationA")
                    statement.setString(3, "Invitation A")
                    statement.setInt(4, 2)
                    statement.setObject(5, tableId)
                    statement.setObject(6, invitationB)
                    statement.setString(7, "ownership-$invitationB")
                    statement.setString(8, "Invitation B")
                    statement.setInt(9, 4)
                    statement.setObject(10, tableId)
                    statement.executeUpdate()
                }
                prepareStatement("INSERT INTO guests(id, invitation_id, name) VALUES (?, ?, 'Guest A'), (?, ?, 'Guest B')").use { statement ->
                    statement.setObject(1, guestA)
                    statement.setObject(2, invitationA)
                    statement.setObject(3, guestB)
                    statement.setObject(4, invitationB)
                    statement.executeUpdate()
                }
            }
            val invitationService = InvitationService(database)
            assertEquals(
                ErrorCode.CONFLICT,
                runCatching {
                    invitationService.update(
                        invitationA,
                        UpdateInvitationRequest("Invitation A", "GROUP", 2, guests = listOf(GuestInput(guestB.toString(), "Hijacked"))),
                        actor,
                        "guest-ownership-test",
                    )
                }.exceptionOrNull().let { (it as ApiException).code },
            )
            database.dataSource.connection.use { connection ->
                connection.prepareStatement("SELECT name FROM guests WHERE id = ? AND invitation_id = ?").use { statement ->
                    statement.setObject(1, guestB)
                    statement.setObject(2, invitationB)
                    statement.executeQuery().use { rows ->
                        rows.next()
                        assertEquals("Guest B", rows.getString(1))
                    }
                }
            }
            assertEquals(6, TableService(database).get(tableId)!!.assignedGuestsCount)
        } finally {
            database.close()
        }
    }
}
