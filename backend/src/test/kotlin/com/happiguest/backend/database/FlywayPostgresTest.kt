package com.happiguest.backend.database

import com.happiguest.backend.config.AppConfig
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.sql.SQLException
import java.util.UUID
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
}
