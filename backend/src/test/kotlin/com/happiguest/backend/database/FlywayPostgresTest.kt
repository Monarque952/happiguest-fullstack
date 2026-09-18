package com.happiguest.backend.database

import com.happiguest.backend.checkins.CheckInRequest
import com.happiguest.backend.checkins.CheckInService
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.config.AppConfig
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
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
        val postgres = PostgreSQLContainer<Nothing>("postgres:16-alpine")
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
        } finally {
            database.close()
        }
    }
}
