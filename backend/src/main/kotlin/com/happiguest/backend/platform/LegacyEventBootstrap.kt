package com.happiguest.backend.platform

import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import java.util.UUID

class LegacyEventBootstrap(
    private val database: DatabaseFactory,
) {
    fun ensure(config: AppConfig) {
        val rawEventId = config.legacyEventId ?: return
        val eventId = parseUuidOrThrow(rawEventId, "LEGACY_EVENT_ID")
        database.transaction {
            requireEventExists(eventId)
            val pendingRows = countUnscopedRows()
            if (pendingRows > 0 && !config.legacyEventBootstrapConfirm) {
                error("LEGACY_EVENT_BOOTSTRAP_CONFIRM=true is required before assigning existing operational rows to LEGACY_EVENT_ID")
            }
            if (pendingRows > 0) assignExistingRows(eventId)
            ensureMemberships(eventId)
        }
    }

    private fun java.sql.Connection.requireEventExists(eventId: UUID) {
        prepareStatement("SELECT 1 FROM events WHERE id = ?").use { statement ->
            statement.setObject(1, eventId)
            statement.executeQuery().use {
                check(it.next()) { "LEGACY_EVENT_ID does not reference an existing event" }
            }
        }
    }

    private fun java.sql.Connection.countUnscopedRows(): Int {
        val tables = listOf("event_tables", "invitations", "check_ins", "access_refusals", "audit_logs")
        return tables.sumOf { table ->
            prepareStatement("SELECT COUNT(*) FROM $table WHERE event_id IS NULL").use { statement ->
                statement.executeQuery().use { rows ->
                    rows.next()
                    rows.getInt(1)
                }
            }
        }
    }

    private fun java.sql.Connection.assignExistingRows(eventId: UUID) {
        listOf("event_tables", "invitations", "check_ins", "access_refusals", "audit_logs").forEach { table ->
            prepareStatement("UPDATE $table SET event_id = ? WHERE event_id IS NULL").use {
                it.setObject(1, eventId)
                it.executeUpdate()
            }
        }
    }

    private fun java.sql.Connection.ensureMemberships(eventId: UUID) {
        prepareStatement(
            """
            INSERT INTO event_memberships(id, event_id, user_id, role, status)
            SELECT gen_random_uuid(), ?, id,
                   CASE role WHEN 'ADMIN' THEN 'PLATFORM_ADMIN' WHEN 'SUPERVISOR' THEN 'SUPERVISOR' ELSE 'CHECKIN_AGENT' END,
                   'ACTIVE'
            FROM users
            WHERE active = TRUE
            ON CONFLICT (event_id, user_id) DO NOTHING
            """.trimIndent(),
        ).use {
            it.setObject(1, eventId)
            it.executeUpdate()
        }
    }
}
