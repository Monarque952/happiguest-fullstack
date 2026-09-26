package com.happiguest.backend.database

import com.happiguest.backend.config.AppConfig
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.sql.SQLException
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@Testcontainers
class MultiTenantMigrationPostgresTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `multi tenant migration creates scoped tables and constraints`() {
        val database = database()
        database.connect()
        try {
            database.dataSource.connection.use { connection ->
                connection
                    .createStatement()
                    .executeQuery(
                        "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name IN ('organizations', 'events', 'event_memberships')",
                    ).use { rows ->
                        rows.next()
                        assertEquals(3, rows.getInt(1))
                    }

                val organizationId = UUID.randomUUID()
                val eventId = UUID.randomUUID()
                val userId = UUID.randomUUID()
                connection
                    .prepareStatement(
                        "INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, 'owner', 'Event Owner', 'test-hash', 'ADMIN')",
                    ).use { statement ->
                        statement.setObject(1, userId)
                        statement.executeUpdate()
                    }
                connection
                    .prepareStatement(
                        "INSERT INTO organizations(id, name, slug) VALUES (?, 'HappiGuest Events', 'happiguest-events')",
                    ).use { statement ->
                        statement.setObject(1, organizationId)
                        statement.executeUpdate()
                    }
                connection
                    .prepareStatement(
                        "INSERT INTO events(id, organization_id, name, status) VALUES (?, ?, 'Mariage Landry & Winnie', 'ACTIVE')",
                    ).use { statement ->
                        statement.setObject(1, eventId)
                        statement.setObject(2, organizationId)
                        statement.executeUpdate()
                    }
                connection
                    .prepareStatement(
                        "INSERT INTO event_memberships(id, event_id, user_id, role, status) VALUES (?, ?, ?, 'EVENT_OWNER', 'ACTIVE')",
                    ).use { statement ->
                        statement.setObject(1, UUID.randomUUID())
                        statement.setObject(2, eventId)
                        statement.setObject(3, userId)
                        statement.executeUpdate()
                    }

                assertTrue(
                    runCatching {
                        connection
                            .prepareStatement(
                                "INSERT INTO event_memberships(id, event_id, user_id, role, status) VALUES (?, ?, ?, 'EVENT_OWNER', 'ACTIVE')",
                            ).use { statement ->
                                statement.setObject(1, UUID.randomUUID())
                                statement.setObject(2, eventId)
                                statement.setObject(3, userId)
                                statement.executeUpdate()
                            }
                    }.exceptionOrNull() is SQLException,
                )

                connection
                    .prepareStatement("SELECT created_at FROM events WHERE id = ?")
                    .use { statement ->
                        statement.setObject(1, eventId)
                        statement.executeQuery().use { rows ->
                            rows.next()
                            assertNotNull(rows.getObject("created_at"))
                        }
                    }
            }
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
}
