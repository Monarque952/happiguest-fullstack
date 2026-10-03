package com.happiguest.backend.organizations

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.CurrentUser
import com.happiguest.backend.common.Role
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@Testcontainers
class OrganizationLifecyclePostgresTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `admin can list update archive and restore organization without physical deletion`() {
        val database = database()
        database.connect()
        try {
            val service = JdbcOrganizationService(database)
            val admin = CurrentUser(UUID.randomUUID(), "admin", "Admin", Role.ADMIN, false)
            database.transaction { insertUser(admin.id) }
            val created = service.create("Lifecycle Org", "lifecycle-${UUID.randomUUID()}", admin)

            assertEquals(OrganizationStatus.ACTIVE, created.status)
            assertEquals(created.id, service.list(admin).single { it.id == created.id }.id)

            val updated = service.update(UUID.fromString(created.id), UpdateOrganizationRequest("Lifecycle Org Updated", "${created.slug}-updated"), admin, "test-update")
            assertEquals("Lifecycle Org Updated", updated.name)
            assertEquals(OrganizationStatus.ACTIVE, updated.status)

            val archived = service.archive(UUID.fromString(created.id), admin, "test-archive")
            assertEquals(OrganizationStatus.ARCHIVED, archived.status)
            assertFailsWith<ApiException> {
                service.update(UUID.fromString(created.id), UpdateOrganizationRequest("Nope", "nope-${UUID.randomUUID()}"), admin, "test-archived-update")
            }

            val restored = service.restore(UUID.fromString(created.id), admin, "test-restore")
            assertEquals(OrganizationStatus.ACTIVE, restored.status)
        } finally {
            database.close()
        }
    }

    @Test
    fun `non admin cannot manage organization lifecycle`() {
        val database = database()
        database.connect()
        try {
            val service = JdbcOrganizationService(database)
            val actor = CurrentUser(UUID.randomUUID(), "agent", "Agent", Role.AGENT, false)
            assertFailsWith<ApiException> { service.create("Forbidden Org", "forbidden-${UUID.randomUUID()}", actor) }
            assertFailsWith<ApiException> { service.list(actor) }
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
        prepareStatement(
            "INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, 'Lifecycle Admin', 'hash', 'ADMIN')",
        ).use { statement ->
            statement.setObject(1, id)
            statement.setString(2, "admin-$id")
            statement.executeUpdate()
        }
    }
}
