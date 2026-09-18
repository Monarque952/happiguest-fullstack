package com.happiguest.backend.invitations

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.security.MessageDigest
import java.sql.Connection
import java.util.UUID

class InvitationService(
    private val database: DatabaseFactory,
) {
    fun resolve(
        qrValue: String,
        actor: UUID,
        requestId: String,
    ): InvitationDto? =
        database.transaction {
            val invitation = findByQr(qrValue)
            if (invitation == null) {
                val fingerprint = MessageDigest.getInstance("SHA-256").digest(qrValue.toByteArray()).joinToString("") { "%02x".format(it) }
                writeAudit(actor, "UNKNOWN_QR_SCANNED", "INVITATION", null, "{\"qrFingerprint\":\"$fingerprint\"}", requestId)
            }
            invitation
        }

    fun get(id: UUID): InvitationDto? = database.transaction { findById(id) }

    fun search(
        query: String,
        page: Int,
        size: Int,
    ): List<InvitationDto> =
        database.transaction {
            val safeSize = size.coerceIn(1, 100)
            val result = mutableListOf<InvitationDto>()
            prepareStatement(
                """
                SELECT DISTINCT i.id FROM invitations i LEFT JOIN guests g ON g.invitation_id = i.id
                LEFT JOIN event_tables t ON t.id = i.table_id
                WHERE i.display_name ILIKE ? OR g.name ILIKE ? OR t.name ILIKE ? OR COALESCE(i.phone, '') ILIKE ?
                ORDER BY i.display_name LIMIT ? OFFSET ?
                """.trimIndent(),
            ).use { statement ->
                val pattern = "%$query%"
                repeat(4) { statement.setString(it + 1, pattern) }
                statement.setInt(5, safeSize)
                statement.setInt(6, page.coerceAtLeast(0) * safeSize)
                statement.executeQuery().use { rows ->
                    while (rows.next()) findById(rows.getObject(1, UUID::class.java))?.let { result += it }
                }
            }
            result
        }

    fun create(
        body: CreateInvitationRequest,
        actor: UUID,
        requestId: String,
    ): InvitationDto =
        database.transaction {
            validate(body.qrValue, body.displayName, body.type, body.capacity, body.guests)
            val id = UUID.randomUUID()
            try {
                insertInvitation(id, body.qrValue, body.displayName, body.type, body.capacity, body.tableId, body.phone, body.notes)
                insertGuests(id, body.guests)
            } catch (_: java.sql.SQLException) {
                throw ApiException(409, ErrorCode.CONFLICT, "Le QR ou une référence existe déjà.")
            }
            writeAudit(actor, "INVITATION_CREATED", "INVITATION", id, requestId = requestId)
            findById(id)!!
        }

    fun update(
        id: UUID,
        body: UpdateInvitationRequest,
        actor: UUID,
        requestId: String,
    ): InvitationDto =
        database.transaction {
            validate(null, body.displayName, body.type, body.capacity, body.guests)
            val current = findById(id) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Invitation introuvable.")
            if (body.capacity <
                current.admittedCount
            ) {
                throw ApiException(409, ErrorCode.CONFLICT, "La capacité ne peut pas être inférieure aux entrées déjà admises.")
            }
            prepareStatement(
                "UPDATE invitations SET display_name = ?, type = ?, capacity = ?, table_id = ?, phone = ?, notes = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
            ).use {
                it.setString(1, body.displayName.trim())
                it.setString(2, body.type)
                it.setInt(3, body.capacity)
                it.setObject(4, body.tableId?.let(UUID::fromString))
                it.setString(5, body.phone)
                it.setString(6, body.notes)
                it.setObject(7, id)
                it.executeUpdate()
            }
            reconcileGuests(id, body.guests)
            writeAudit(actor, "INVITATION_UPDATED", "INVITATION", id, requestId = requestId)
            findById(id)!!
        }

    fun changeStatus(
        id: UUID,
        status: String,
        reason: String?,
        actor: UUID,
        requestId: String,
    ): InvitationDto =
        database.transaction {
            if (findById(id) == null) throw ApiException(404, ErrorCode.NOT_FOUND, "Invitation introuvable.")
            if (status == "CANCELLED" &&
                reason.isNullOrBlank()
            ) {
                throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Une raison est obligatoire pour annuler.")
            }
            val action =
                when (status) {
                    "BLOCKED" -> "INVITATION_BLOCKED"
                    "ACTIVE" -> "INVITATION_UNBLOCKED"
                    "CANCELLED" -> "INVITATION_CANCELLED"
                    else -> throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Statut non commandable.")
                }
            prepareStatement("UPDATE invitations SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setString(1, status)
                it.setObject(2, id)
                it.executeUpdate()
            }
            writeAudit(actor, action, "INVITATION", id, requestId = requestId)
            findById(id)!!
        }

    private fun Connection.insertInvitation(
        id: UUID,
        qr: String,
        name: String,
        type: String,
        capacity: Int,
        tableId: String?,
        phone: String?,
        notes: String?,
    ) {
        prepareStatement(
            "INSERT INTO invitations(id, qr_value, display_name, type, capacity, status, table_id, phone, notes) VALUES (?, ?, ?, ?, ?, 'ACTIVE', ?, ?, ?)",
        ).use {
            it.setObject(1, id)
            it.setString(2, qr)
            it.setString(3, name.trim())
            it.setString(4, type)
            it.setInt(5, capacity)
            it.setObject(6, tableId?.let(UUID::fromString))
            it.setString(7, phone)
            it.setString(8, notes)
            it.executeUpdate()
        }
    }

    private fun Connection.insertGuests(
        invitationId: UUID,
        guests: List<GuestInput>,
    ) {
        guests.forEach { guest ->
            prepareStatement("INSERT INTO guests(id, invitation_id, name) VALUES (?, ?, ?)").use {
                it.setObject(1, UUID.randomUUID())
                it.setObject(2, invitationId)
                it.setString(3, guest.name.trim())
                it.executeUpdate()
            }
        }
    }

    private fun Connection.reconcileGuests(
        invitationId: UUID,
        drafts: List<GuestInput>,
    ) {
        val retained = drafts.mapNotNull { it.id }.map(UUID::fromString).toSet()
        if (retained.isEmpty()) {
            prepareStatement("DELETE FROM guests WHERE invitation_id = ?").use {
                it.setObject(1, invitationId)
                it.executeUpdate()
            }
        } else {
            prepareStatement("DELETE FROM guests WHERE invitation_id = ? AND id <> ALL (?)").use { statement ->
                statement.setObject(1, invitationId)
                statement.setArray(2, createArrayOf("uuid", retained.toTypedArray()))
                statement.executeUpdate()
            }
        }
        drafts.forEach { draft ->
            val id = draft.id?.let(UUID::fromString) ?: UUID.randomUUID()
            prepareStatement(
                "INSERT INTO guests(id, invitation_id, name) VALUES (?, ?, ?) ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, updated_at = CURRENT_TIMESTAMP",
            ).use {
                it.setObject(1, id)
                it.setObject(2, invitationId)
                it.setString(3, draft.name.trim())
                it.executeUpdate()
            }
        }
    }

    private fun Connection.findByQr(qr: String): InvitationDto? = find("i.qr_value = ?", qr)

    private fun Connection.findById(id: UUID): InvitationDto? = find("i.id = ?", id)

    private fun Connection.find(
        predicate: String,
        value: Any,
    ): InvitationDto? {
        prepareStatement(
            "SELECT i.id, i.qr_value, i.display_name, i.type, i.capacity, i.admitted_count, i.table_id, i.phone, i.notes, i.status FROM invitations i WHERE $predicate",
        ).use { statement ->
            statement.setObject(1, value)
            statement.executeQuery().use { rows ->
                if (!rows.next()) return null
                val id = rows.getObject("id", UUID::class.java)
                val guests = mutableListOf<GuestInput>()
                prepareStatement("SELECT id, name FROM guests WHERE invitation_id = ? ORDER BY created_at").use { guestStatement ->
                    guestStatement.setObject(1, id)
                    guestStatement.executeQuery().use { guestRows ->
                        while (guestRows.next()) {
                            guests +=
                                GuestInput(guestRows.getObject("id", UUID::class.java).toString(), guestRows.getString("name"))
                        }
                    }
                }
                val capacity = rows.getInt("capacity")
                val admitted = rows.getInt("admitted_count")
                return InvitationDto(
                    id.toString(),
                    rows.getString("qr_value"),
                    rows.getString("display_name"),
                    rows.getString("type"),
                    capacity,
                    admitted,
                    (
                        capacity -
                            admitted
                    ).coerceAtLeast(0),
                    rows.getObject("table_id")?.toString(),
                    rows.getString("phone"),
                    rows.getString("notes"),
                    rows.getString("status"),
                    guests,
                )
            }
        }
    }

    private fun validate(
        qr: String?,
        name: String,
        type: String,
        capacity: Int,
        guests: List<GuestInput>,
    ) {
        if ((qr != null && qr.isEmpty()) || name.isBlank() || type !in setOf("SINGLE", "COUPLE", "GROUP") || capacity <= 0 ||
            guests.any { it.name.isBlank() }
        ) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Données d'invitation invalides.")
        }
    }
}
