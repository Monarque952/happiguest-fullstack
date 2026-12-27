package com.happiguest.backend.audit

import java.sql.Connection
import java.util.UUID

fun Connection.writeAudit(
    actorId: UUID?,
    action: String,
    entityType: String?,
    entityId: UUID?,
    metadata: String = "{}",
    requestId: String,
    eventId: UUID? = null,
) {
    prepareStatement(
        "INSERT INTO audit_logs(id, actor_user_id, action, entity_type, entity_id, metadata, request_id, event_id) VALUES (?, ?, ?, ?, ?, ?::jsonb, ?, ?)",
    ).use {
        it.setObject(1, UUID.randomUUID())
        it.setObject(2, actorId)
        it.setString(3, action)
        it.setString(4, entityType)
        it.setObject(5, entityId)
        it.setString(6, metadata)
        it.setString(7, requestId)
        it.setObject(8, eventId)
        it.executeUpdate()
    }
}
