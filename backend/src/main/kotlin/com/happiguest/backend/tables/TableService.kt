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
    fun list(): List<TableDto> = database.transaction { queryTables(null) }

    fun get(id: UUID): TableDto? = database.transaction { queryTables(id).firstOrNull() }

    fun create(
        body: TableRequest,
        actor: UUID,
        requestId: String,
    ): TableDto =
        database.transaction {
            validate(body)
            val id = UUID.randomUUID()
            try {
                prepareStatement("INSERT INTO event_tables(id, name, capacity, notes) VALUES (?, ?, ?, ?)").use {
                    it.setObject(1, id)
                    it.setString(2, body.name.trim())
                    it.setObject(3, body.capacity)
                    it.setString(4, body.notes)
                    it.executeUpdate()
                }
            } catch (_: java.sql.SQLException) {
                throw ApiException(409, ErrorCode.CONFLICT, "Le nom de table existe déjà.")
            }
            writeAudit(actor, "TABLE_CREATED", "TABLE", id, requestId = requestId)
            queryTables(id).single()
        }

    fun update(
        id: UUID,
        body: TableRequest,
        actor: UUID,
        requestId: String,
    ): TableDto =
        database.transaction {
            validate(body)
            ensureExists(id)
            prepareStatement("UPDATE event_tables SET name = ?, capacity = ?, notes = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setString(1, body.name.trim())
                it.setObject(2, body.capacity)
                it.setString(3, body.notes)
                it.setObject(4, id)
                it.executeUpdate()
            }
            writeAudit(actor, "TABLE_UPDATED", "TABLE", id, requestId = requestId)
            queryTables(id).single()
        }

    fun delete(
        id: UUID,
        actor: UUID,
        requestId: String,
    ) = database.transaction {
        ensureExists(id)
        try {
            prepareStatement("DELETE FROM event_tables WHERE id = ?").use {
                it.setObject(1, id)
                it.executeUpdate()
            }
        } catch (
            _: java.sql.SQLException,
        ) {
            throw ApiException(409, ErrorCode.CONFLICT, "Cette table est référencée par des invitations.")
        }
        writeAudit(actor, "TABLE_DELETED", "TABLE", id, requestId = requestId)
    }

    private fun Connection.queryTables(id: UUID?): List<TableDto> {
        val result = mutableListOf<TableDto>()
        val sql =
            """
            SELECT t.id, t.name, t.capacity, t.notes,
              COUNT(DISTINCT i.id) invitation_count,
              COALESCE(SUM(i.admitted_count), 0) assigned_guests_count
            FROM event_tables t LEFT JOIN invitations i ON i.table_id = t.id
            ${if (id == null) "" else "WHERE t.id = ?"}
            GROUP BY t.id ORDER BY t.name
            """.trimIndent()
        prepareStatement(sql).use { statement ->
            if (id != null) statement.setObject(1, id)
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

    private fun Connection.ensureExists(id: UUID) {
        prepareStatement("SELECT 1 FROM event_tables WHERE id = ?").use { statement ->
            statement.setObject(1, id)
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
