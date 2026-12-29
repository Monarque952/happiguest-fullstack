package com.happiguest.backend.invitations

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.common.Role
import com.happiguest.backend.common.parseUuidOrThrow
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
        role: Role,
        eventId: UUID? = null,
    ): InvitationDto? =
        database.transaction {
            val invitation = findByQr(qrValue, role == Role.ADMIN, eventId)
            if (invitation == null) {
                val fingerprint = MessageDigest.getInstance("SHA-256").digest(qrValue.toByteArray()).joinToString("") { "%02x".format(it) }
                writeAudit(actor, "UNKNOWN_QR_SCANNED", "INVITATION", null, "{\"qrFingerprint\":\"$fingerprint\"}", requestId, eventId)
            }
            invitation
        }

    fun get(
        id: UUID,
        role: Role,
        eventId: UUID? = null,
    ): InvitationDto? = database.transaction { findById(id, role == Role.ADMIN, eventId) }

    fun search(
        query: String,
        page: Int,
        size: Int,
        role: Role = Role.ADMIN,
        eventId: UUID? = null,
    ): List<InvitationDto> =
        database.transaction {
            val safeSize = size.coerceIn(1, 100)
            val result = mutableListOf<InvitationDto>()
            prepareStatement(
                """
                SELECT i.id, i.display_name FROM invitations i LEFT JOIN guests g ON g.invitation_id = i.id
                LEFT JOIN event_tables t ON t.id = i.table_id
                WHERE (i.display_name ILIKE ? OR g.name ILIKE ? OR t.name ILIKE ? OR COALESCE(i.phone, '') ILIKE ? OR i.qr_value = ?)
                  AND (CAST(? AS UUID) IS NULL OR i.event_id = CAST(? AS UUID))
                GROUP BY i.id, i.display_name
                ORDER BY i.display_name LIMIT ? OFFSET ?
                """.trimIndent(),
            ).use { statement ->
                val pattern = "%$query%"
                repeat(4) { statement.setString(it + 1, pattern) }
                statement.setString(5, query)
                statement.setObject(6, eventId)
                statement.setObject(7, eventId)
                statement.setInt(8, safeSize)
                statement.setInt(9, page.coerceAtLeast(0) * safeSize)
                statement.executeQuery().use { rows ->
                    while (rows.next()) findById(rows.getObject(1, UUID::class.java), role == Role.ADMIN, eventId)?.let { result += it }
                }
            }
            result
        }

    fun create(
        body: CreateInvitationRequest,
        actor: UUID,
        requestId: String,
        eventId: UUID? = null,
    ): InvitationDto =
        database.transaction {
            validate(body.qrValue, body.displayName, body.type, body.capacity, body.guests)
            requireTableInEvent(body.tableId, eventId)
            if (eventId != null) {
                val managedOrg =
                    prepareStatement("SELECT e.organization_id FROM events e WHERE e.id=? AND EXISTS (SELECT 1 FROM organization_owners o WHERE o.organization_id=e.organization_id)").use {
                        it.setObject(1, eventId)
                        it.executeQuery().use { r -> if (r.next()) r.getObject(1, UUID::class.java) else null }
                    }
                if (managedOrg != null) {
                    com.happiguest.backend.commerce.CommerceService(database).consume(
                        this,
                        managedOrg,
                        "HG-INV-SELF",
                        1,
                        "invitation:${body.qrValue}".let {
                            MessageDigest.getInstance("SHA-256").digest(it.toByteArray()).joinToString("") { byte -> "%02x".format(byte) }
                        },
                    )
                }
            }
            val id = UUID.randomUUID()
            try {
                insertInvitation(id, body.qrValue, body.displayName, body.type, body.capacity, body.tableId, body.phone, body.notes, eventId)
                insertGuests(id, body.guests)
                eventId?.let { accessEventId ->
                    prepareStatement("INSERT INTO access_entitlements(id,event_id,invitation_id) VALUES (?,?,?)").use {
                        it.setObject(1, UUID.randomUUID())
                        it.setObject(2, accessEventId)
                        it.setObject(3, id)
                        it.executeUpdate()
                    }
                }
            } catch (_: java.sql.SQLException) {
                throw ApiException(409, ErrorCode.CONFLICT, "Le QR ou une référence existe déjà.")
            }
            writeAudit(actor, "INVITATION_CREATED", "INVITATION", id, requestId = requestId, eventId = eventId)
            findById(id, eventId = eventId)!!
        }

    fun update(
        id: UUID,
        body: UpdateInvitationRequest,
        actor: UUID,
        requestId: String,
        eventId: UUID? = null,
    ): InvitationDto =
        database.transaction {
            validate(null, body.displayName, body.type, body.capacity, body.guests)
            val current = findById(id, eventId = eventId) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Invitation introuvable.")
            requireTableInEvent(body.tableId, eventId)
            if (body.capacity < current.admittedCount) {
                throw ApiException(409, ErrorCode.CONFLICT, "La capacité ne peut pas être inférieure aux entrées déjà admises.")
            }
            val status =
                if (current.status == "BLOCKED" || current.status == "CANCELLED") {
                    current.status
                } else {
                    operationalStatus(current.admittedCount, body.capacity)
                }
            prepareStatement(
                "UPDATE invitations SET display_name = ?, type = ?, capacity = ?, admitted_count = ?, status = ?, table_id = ?, phone = ?, notes = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND (CAST(? AS UUID) IS NULL OR event_id = CAST(? AS UUID))",
            ).use {
                it.setString(1, body.displayName.trim())
                it.setString(2, body.type)
                it.setInt(3, body.capacity)
                it.setInt(4, current.admittedCount)
                it.setString(5, status)
                it.setObject(6, body.tableId?.let { tableId -> parseUuidOrThrow(tableId, "tableId") })
                it.setString(7, body.phone)
                it.setString(8, body.notes)
                it.setObject(9, id)
                it.setObject(10, eventId)
                it.setObject(11, eventId)
                it.executeUpdate()
            }
            reconcileGuests(id, body.guests)
            writeAudit(actor, "INVITATION_UPDATED", "INVITATION", id, requestId = requestId, eventId = eventId)
            findById(id)!!
        }

    fun changeStatus(
        id: UUID,
        command: String,
        reason: String?,
        actor: UUID,
        requestId: String,
        role: Role = Role.ADMIN,
        eventId: UUID? = null,
    ): InvitationDto =
        database.transaction {
            val current = lockState(id, eventId) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Invitation introuvable.")
            if (command == "CANCEL" &&
                reason.isNullOrBlank()
            ) {
                throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Une raison est obligatoire pour annuler.")
            }
            val action =
                when (command) {
                    "BLOCKED" -> "INVITATION_BLOCKED"
                    "UNBLOCK" -> "INVITATION_UNBLOCKED"
                    "CANCEL" -> "INVITATION_CANCELLED"
                    else -> throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Statut non commandable.")
                }
            if (current.status == "CANCELLED" && command != "CANCEL") {
                throw ApiException(409, ErrorCode.CONFLICT, "Une invitation annulée est terminale.")
            }
            val nextStatus =
                when (command) {
                    "BLOCKED" -> "BLOCKED"
                    "UNBLOCK" -> statusAfterUnblock(current.status, current.admittedCount, current.capacity)
                    "CANCEL" -> "CANCELLED"
                    else -> error("unreachable")
                }
            prepareStatement("UPDATE invitations SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setString(1, nextStatus)
                it.setObject(2, id)
                it.executeUpdate()
            }
            val metadata =
                reason?.takeIf(String::isNotBlank)?.let {
                    val escaped = it.replace("\\", "\\\\").replace("\"", "\\\"")
                    "{\"reason\":\"$escaped\"}"
                } ?: "{}"
            writeAudit(actor, action, "INVITATION", id, metadata = metadata, requestId = requestId, eventId = eventId)
            findById(id, includeQr = role == Role.ADMIN, eventId = eventId)!!
        }

    private fun Connection.lockState(
        id: UUID,
        eventId: UUID? = null,
    ): InvitationState? =
        prepareStatement(
            "SELECT status, capacity, admitted_count FROM invitations WHERE id = ? AND (CAST(? AS UUID) IS NULL OR event_id = CAST(? AS UUID)) FOR UPDATE",
        ).use { statement ->
            statement.setObject(1, id)
            statement.setObject(2, eventId)
            statement.setObject(3, eventId)
            statement.executeQuery().use { rows ->
                if (rows.next()) InvitationState(rows.getString("status"), rows.getInt("capacity"), rows.getInt("admitted_count")) else null
            }
        }

    private fun Connection.requireTableInEvent(
        tableId: String?,
        eventId: UUID?,
    ) {
        if (tableId == null) return
        val id = parseUuidOrThrow(tableId, "tableId")
        val exists =
            prepareStatement("SELECT 1 FROM event_tables WHERE id = ? AND event_id IS NOT DISTINCT FROM CAST(? AS UUID) FOR SHARE").use {
                it.setObject(1, id)
                it.setObject(2, eventId)
                it.executeQuery().use { rows -> rows.next() }
            }
        if (!exists) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "La table n'appartient pas à cet événement.")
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
        eventId: UUID?,
    ) {
        prepareStatement(
            "INSERT INTO invitations(id, qr_value, display_name, type, capacity, status, table_id, phone, notes, event_id) VALUES (?, ?, ?, ?, ?, 'ACTIVE', ?, ?, ?, ?)",
        ).use {
            it.setObject(1, id)
            it.setString(2, qr)
            it.setString(3, name.trim())
            it.setString(4, type)
            it.setInt(5, capacity)
            it.setObject(6, tableId?.let { value -> parseUuidOrThrow(value, "tableId") })
            it.setString(7, phone)
            it.setString(8, notes)
            it.setObject(9, eventId)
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
        val retained = drafts.mapNotNull { it.id }.map { parseUuidOrThrow(it, "guestId") }.toSet()
        retained.forEach { guestId ->
            prepareStatement("SELECT invitation_id FROM guests WHERE id = ?").use { statement ->
                statement.setObject(1, guestId)
                statement.executeQuery().use { rows ->
                    if (!rows.next() || rows.getObject("invitation_id", UUID::class.java) != invitationId) {
                        throw ApiException(409, ErrorCode.CONFLICT, "Le guest ne appartient pas à cette invitation.")
                    }
                }
            }
        }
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
            val id = draft.id?.let { parseUuidOrThrow(it, "guestId") }
            if (id == null) {
                prepareStatement("INSERT INTO guests(id, invitation_id, name) VALUES (?, ?, ?)").use {
                    it.setObject(1, UUID.randomUUID())
                    it.setObject(2, invitationId)
                    it.setString(3, draft.name.trim())
                    it.executeUpdate()
                }
            } else {
                prepareStatement("UPDATE guests SET name = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND invitation_id = ?").use {
                    it.setString(1, draft.name.trim())
                    it.setObject(2, id)
                    it.setObject(3, invitationId)
                    it.executeUpdate()
                }
            }
        }
    }

    private fun Connection.findByQr(
        qr: String,
        includeQr: Boolean,
        eventId: UUID? = null,
    ): InvitationDto? = find("i.qr_value = ?", qr, includeQr, eventId)

    private fun Connection.findById(
        id: UUID,
        includeQr: Boolean = true,
        eventId: UUID? = null,
    ): InvitationDto? = find("i.id = ?", id, includeQr, eventId)

    private fun Connection.find(
        predicate: String,
        value: Any,
        includeQr: Boolean = true,
        eventId: UUID? = null,
    ): InvitationDto? {
        prepareStatement(
            "SELECT i.id, i.qr_value, i.display_name, i.type, i.capacity, i.admitted_count, i.table_id, t.name AS table_name, i.phone, i.notes, i.status FROM invitations i LEFT JOIN event_tables t ON t.id = i.table_id WHERE $predicate AND (CAST(? AS UUID) IS NULL OR i.event_id = CAST(? AS UUID))",
        ).use { statement ->
            statement.setObject(1, value)
            statement.setObject(2, eventId)
            statement.setObject(3, eventId)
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
                    if (includeQr) rows.getString("qr_value") else null,
                    rows.getString("display_name"),
                    rows.getString("type"),
                    capacity,
                    admitted,
                    (
                        capacity -
                            admitted
                    ).coerceAtLeast(0),
                    rows.getObject("table_id")?.toString(),
                    rows.getString("table_name"),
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

    private data class InvitationState(
        val status: String,
        val capacity: Int,
        val admittedCount: Int,
    )
}
