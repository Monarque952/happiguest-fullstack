package com.happiguest.backend.events

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.CurrentUser
import com.happiguest.backend.common.Role
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.time.Instant
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@Testcontainers
class EventLifecyclePostgresTest {
    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")
    }

    @Test
    fun `event can be edited and active lifecycle is explicit`() {
        val database = database()
        database.connect()
        try {
            val organizationId = UUID.randomUUID()
            val adminId = UUID.randomUUID()
            database.transaction {
                insertUser(adminId, "ADMIN")
                insertOrganization(organizationId)
            }
            val admin = CurrentUser(adminId, "admin-$adminId", "Admin", Role.ADMIN, false)
            val service = JdbcEventService(database)
            val created = service.create(organizationId, CreateEventRequest("Lifecycle Event"), admin)
            assertEquals(EventStatus.DRAFT, created.status)

            val startsAt = Instant.parse("2026-10-10T10:00:00Z").toString()
            val endsAt = Instant.parse("2026-10-10T18:00:00Z").toString()
            val updated = service.update(UUID.fromString(created.id), UpdateEventRequest("Updated Event", startsAt, endsAt), admin, "test-event-update")
            assertEquals("Updated Event", updated.name)
            assertEquals(startsAt, updated.startsAt)
            assertFailsWith<ApiException> {
                service.update(UUID.fromString(created.id), UpdateEventRequest("Invalid", endsAt, startsAt), admin, "test-invalid-dates")
            }

            val archived = service.archive(UUID.fromString(created.id), admin)
            assertEquals(EventStatus.ARCHIVED, archived.status)
            assertFailsWith<ApiException> {
                service.update(UUID.fromString(created.id), UpdateEventRequest("Nope", startsAt, endsAt), admin, "test-archived-event")
            }
            val eventId = UUID.fromString(created.id)
            assertEquals(EventStatus.DRAFT, service.restore(eventId, admin).status)
            assertEquals(EventStatus.ACTIVE, service.publish(eventId, admin, "publish").status)
            assertEquals(EventStatus.ACTIVE, service.publish(eventId, admin, "repeat").status)
        } finally {
            database.close()
        }
    }

    @Test
    fun `publication rejects incomplete and archived events`() {
        val database = database()
        database.connect()
        try {
            val organizationId = UUID.randomUUID()
            val adminId = UUID.randomUUID()
            database.transaction {
                insertUser(adminId, "ADMIN")
                insertOrganization(organizationId)
            }
            val admin = CurrentUser(adminId, "admin-$adminId", "Admin", Role.ADMIN, false)
            val service = JdbcEventService(database)
            val eventId = UUID.fromString(service.create(organizationId, CreateEventRequest("Incomplete"), admin).id)
            assertEquals(400, assertFailsWith<ApiException> { service.publish(eventId, admin, "incomplete") }.status)
            assertEquals(EventStatus.ARCHIVED, service.archive(eventId, admin).status)
            assertEquals(409, assertFailsWith<ApiException> { service.publish(eventId, admin, "archived") }.status)
            assertEquals(EventStatus.DRAFT, service.restore(eventId, admin).status)
            assertEquals(400, assertFailsWith<ApiException> { service.publish(eventId, admin, "restored") }.status)
        } finally {
            database.close()
        }
    }

    @Test
    fun `event creation is rejected for archived organization`() {
        val database = database()
        database.connect()
        try {
            val organizationId = UUID.randomUUID()
            val adminId = UUID.randomUUID()
            database.transaction {
                insertUser(adminId, "ADMIN")
                insertOrganization(organizationId, archived = true)
            }
            val admin = CurrentUser(adminId, "admin-$adminId", "Admin", Role.ADMIN, false)
            assertFailsWith<ApiException> {
                JdbcEventService(database).create(organizationId, CreateEventRequest("Blocked Event"), admin)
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

    private fun java.sql.Connection.insertUser(
        id: UUID,
        role: String,
    ) {
        prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, 'Lifecycle User', 'hash', ?)").use {
            it.setObject(1, id)
            it.setString(2, "event-$id")
            it.setString(3, role)
            it.executeUpdate()
        }
    }

    private fun java.sql.Connection.insertOrganization(
        id: UUID,
        archived: Boolean = false,
    ) {
        prepareStatement("INSERT INTO organizations(id, name, slug, status, archived_at) VALUES (?, 'Lifecycle Org', ?, ?, ?)").use {
            it.setObject(1, id)
            it.setString(2, "event-org-$id")
            it.setString(3, if (archived) "ARCHIVED" else "ACTIVE")
            it.setTimestamp(4, if (archived) java.sql.Timestamp.from(Instant.now()) else null)
            it.executeUpdate()
        }
    }
}
