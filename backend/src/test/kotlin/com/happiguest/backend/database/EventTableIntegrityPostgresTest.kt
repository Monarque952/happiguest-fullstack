package com.happiguest.backend.database

import com.happiguest.backend.config.AppConfig
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.sql.SQLException
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertFailsWith

@Testcontainers
class EventTableIntegrityPostgresTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `names are unique per event and cross event assignments are rejected`() {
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
        try {
            val org = UUID.randomUUID()
            val a = UUID.randomUUID()
            val b = UUID.randomUUID()
            val table = UUID.randomUUID()
            database.transaction {
                prepareStatement("INSERT INTO organizations(id, name, slug) VALUES (?, 'Org', ?)").use {
                    it.setObject(1, org)
                    it.setString(2, "org-$org")
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO events(id, organization_id, name, status) VALUES (?, ?, 'A', 'ACTIVE'), (?, ?, 'B', 'ACTIVE')").use {
                    it.setObject(1, a)
                    it.setObject(2, org)
                    it.setObject(3, b)
                    it.setObject(4, org)
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO event_tables(id, name, event_id) VALUES (?, 'Table 1', ?), (?, 'Table 1', ?)").use {
                    it.setObject(1, table)
                    it.setObject(2, a)
                    it.setObject(3, UUID.randomUUID())
                    it.setObject(4, b)
                    it.executeUpdate()
                }
            }
            assertFailsWith<SQLException> {
                database.transaction {
                    prepareStatement("INSERT INTO event_tables(id, name, event_id) VALUES (?, ' table 1 ', ?)").use {
                        it.setObject(1, UUID.randomUUID())
                        it.setObject(2, a)
                        it.executeUpdate()
                    }
                }
            }
            assertFailsWith<SQLException> {
                database.transaction {
                    prepareStatement("INSERT INTO invitations(id, qr_value, display_name, type, capacity, status, table_id, event_id) VALUES (?, ?, 'Test', 'SINGLE', 1, 'ACTIVE', ?, ?)").use {
                        it.setObject(1, UUID.randomUUID())
                        it.setString(2, UUID.randomUUID().toString())
                        it.setObject(3, table)
                        it.setObject(4, b)
                        it.executeUpdate()
                    }
                }
            }
        } finally {
            database.close()
        }
    }
}
