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
    ): List<AuditDto> =
        database.transaction {
            val result = mutableListOf<AuditDto>()
            val safeSize = size.coerceIn(1, 100)
            val sql = "SELECT id, actor_user_id, action, entity_type, entity_id, metadata::text, request_id, created_at FROM audit_logs ${if (action == null) "" else "WHERE action = ?"} ORDER BY created_at DESC LIMIT ? OFFSET ?"
            prepareStatement(sql).use { statement ->
                var index = 1
                if (action != null) statement.setString(index++, action)
                statement.setInt(index++, safeSize)
                statement.setInt(index, page.coerceAtLeast(0) * safeSize)
                statement.executeQuery().use { rows ->
                    while (rows.next()) {
                        result +=
                            AuditDto(
                                rows.getObject("id", UUID::class.java).toString(),
                                rows.getObject("actor_user_id")?.toString(),
                                rows.getString("action"),
                                rows.getString("entity_type"),
                                rows.getObject("entity_id")?.toString(),
                                rows.getString("metadata"),
                                rows.getString("request_id"),
                                rows.getTimestamp("created_at").toInstant().toString(),
                            )
                    }
                }
            }
            result
        }
}
