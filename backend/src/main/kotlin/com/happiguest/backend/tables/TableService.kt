package com.happiguest.backend.tables

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.sql.Connection
import java.util.UUID

class TableService(
    private val database: DatabaseFactory,
) {
    fun list(eventId: UUID? = null): List<TableDto> = database.transaction { queryTables(null, eventId) }

    fun get(
        id: UUID,
        eventId: UUID? = null,
    ): TableDto? = database.transaction { queryTables(id, eventId).firstOrNull() }

    fun create(
        body: TableRequest,
        actor: UUID,
        requestId: String,
        eventId: UUID? = null,
    ): TableDto =
        database.transaction {
            validate(body)
            val id = UUID.randomUUID()
            try {
                prepareStatement("INSERT INTO event_tables(id, name, capacity, notes, event_id) VALUES (?, ?, ?, ?, ?)").use {
                    it.setObject(1, id)
                    it.setString(2, body.name.trim())
                    it.setObject(3, body.capacity)
                    it.setString(4, body.notes)
                    it.setObject(5, eventId)
                    it.executeUpdate()
                }
            } catch (_: java.sql.SQLException) {
                throw ApiException(409, ErrorCode.CONFLICT, "Le nom de table existe déjà.")
            }
            writeAudit(actor, "TABLE_CREATED", "TABLE", id, requestId = requestId, eventId = eventId)
            queryTables(id, eventId).single()
        }

    fun update(
        id: UUID,
        body: TableRequest,
        actor: UUID,
        requestId: String,
        eventId: UUID? = null,
    ): TableDto =
        database.transaction {
            validate(body)
            ensureExists(id, eventId)
            prepareStatement("UPDATE event_tables SET name = ?, capacity = ?, notes = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setString(1, body.name.trim())
                it.setObject(2, body.capacity)
                it.setString(3, body.notes)
                it.setObject(4, id)
                it.executeUpdate()
            }
            writeAudit(actor, "TABLE_UPDATED", "TABLE", id, requestId = requestId, eventId = eventId)
            queryTables(id, eventId).single()
        }

    fun delete(
        id: UUID,
        actor: UUID,
        requestId: String,
        eventId: UUID? = null,
    ) = database.transaction {
        ensureExists(id, eventId)
        try {
            prepareStatement("DELETE FROM event_tables WHERE id = ? AND (CAST(? AS UUID) IS NULL OR event_id = CAST(? AS UUID))").use {
                it.setObject(1, id)
                it.setObject(2, eventId)
                it.setObject(3, eventId)
                it.executeUpdate()
            }
        } catch (
            _: java.sql.SQLException,
        ) {
            throw ApiException(409, ErrorCode.CONFLICT, "Cette table est référencée par des invitations.")
        }
        writeAudit(actor, "TABLE_DELETED", "TABLE", id, requestId = requestId, eventId = eventId)
    }

    private fun Connection.queryTables(
        id: UUID?,
        eventId: UUID?,
    ): List<TableDto> {
        val result = mutableListOf<TableDto>()
        val sql =
            """
            SELECT t.id, t.name, t.capacity, t.notes,
              COUNT(DISTINCT i.id) invitation_count,
              COALESCE(SUM(i.capacity), 0) assigned_guests_count
            FROM event_tables t LEFT JOIN invitations i ON i.table_id = t.id
            WHERE (CAST(? AS UUID) IS NULL OR t.event_id = CAST(? AS UUID)) AND (${if (id == null) "TRUE" else "t.id = ?"})
            GROUP BY t.id ORDER BY t.name
            """.trimIndent()
        prepareStatement(sql).use { statement ->
            statement.setObject(1, eventId)
            statement.setObject(2, eventId)
            if (id != null) statement.setObject(3, id)
            statement.executeQuery().use { rows ->
                while (rows.next()) {
                    val capacity = rows.getObject("capacity")?.let { (it as Number).toInt() }
                    result +=
                        TableDto(
                            rows.getObject("id", UUID::class.java).toString(),
                            rows.getString("name"),
                            capacity,
                            rows.getString("notes"),
                            rows.getInt("invitation_count"),
                            rows.getInt("assigned_guests_count"),
                        )
                }
            }
        }
        return result
    }

    private fun Connection.ensureExists(
        id: UUID,
        eventId: UUID?,
    ) {
        prepareStatement(
            "SELECT 1 FROM event_tables WHERE id = ? AND (CAST(? AS UUID) IS NULL OR event_id = CAST(? AS UUID))",
        ).use { statement ->
            statement.setObject(1, id)
            statement.setObject(2, eventId)
            statement.setObject(3, eventId)
            statement.executeQuery().use { rows -> if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Table introuvable.") }
        }
    }

    private fun validate(body: TableRequest) {
        if (body.name.isBlank() ||
            (body.capacity != null && body.capacity <= 0)
        ) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Nom ou capacité de table invalide.")
        }
    }
}
