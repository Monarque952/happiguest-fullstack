package com.happiguest.backend.audit

import com.happiguest.backend.database.DatabaseFactory
import java.util.UUID

class AuditService(
    private val database: DatabaseFactory,
) {
    fun list(
        page: Int,
        size: Int,
        action: String?,
        eventId: UUID? = null,
    ): List<AuditDto> =
        database.transaction {
            val result = mutableListOf<AuditDto>()
            val safeSize = size.coerceIn(1, 100)
            val sql =
                "SELECT a.id, a.actor_user_id, u.display_name AS actor_display_name, " +
                    "a.action, a.entity_type, a.entity_id, i.display_name AS invitation_name, " +
                    "a.metadata::text, a.request_id, a.created_at " +
                    "FROM audit_logs a " +
                    "LEFT JOIN users u ON u.id = a.actor_user_id " +
                    "LEFT JOIN invitations i ON i.id = a.entity_id AND a.entity_type = 'INVITATION' " +
                    "WHERE (CAST(? AS UUID) IS NULL OR a.event_id = CAST(? AS UUID)) " +
                    (if (action == null) "" else "AND a.action = ? ") +
                    "ORDER BY a.created_at DESC LIMIT ? OFFSET ?"
            prepareStatement(sql).use { statement ->
                var index = 1
                statement.setObject(index++, eventId)
                statement.setObject(index++, eventId)
                if (action != null) statement.setString(index++, action)
                statement.setInt(index++, safeSize)
                statement.setInt(index, page.coerceAtLeast(0) * safeSize)
                statement.executeQuery().use { rows ->
                    while (rows.next()) {
                        result +=
                            AuditDto(
                                rows.getObject("id", UUID::class.java).toString(),
                                rows.getObject("actor_user_id")?.toString(),
                                rows.getString("actor_display_name"),
                                rows.getString("action"),
                                rows.getString("entity_type"),
                                rows.getObject("entity_id")?.toString(),
                                rows.getString("invitation_name"),
                                humanDescription(
                                    rows.getString("action"),
                                    rows.getString("invitation_name"),
                                    rows.getString("metadata"),
                                ),
                                rows.getString("metadata"),
                                rows.getString("request_id"),
                                rows.getTimestamp("created_at").toInstant().toString(),
                            )
                    }
                }
            }
            result
        }

    private fun humanDescription(
        action: String,
        invitationName: String?,
        metadata: String,
    ): String {
        val target = invitationName?.let { " — $it" }.orEmpty()
        val reason =
            Regex("\\\"reason\\\"\\s*:\\s*\\\"([^\\\"]*)\\\"")
                .find(metadata)
                ?.groupValues
                ?.getOrNull(1)
        return when {
            reason != null -> "$action$target : $reason"
            target.isNotBlank() -> "$action$target"
            else -> action
        }
    }
}
