package com.happiguest.backend.invitations

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.commerce.CommerceService
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.unifiedqr.UnifiedQrService
import java.security.MessageDigest
import java.sql.Connection
import java.util.UUID

@kotlinx.serialization.Serializable
data class InvitationImportCommitRequest(
    val idempotencyKey: String,
    val csv: String,
)

@kotlinx.serialization.Serializable
data class InvitationImportCommitRow(
    val rowNumber: Int,
    val invitationId: String,
    val unifiedQrUrl: String,
)

@kotlinx.serialization.Serializable
data class InvitationImportCommitResponse(
    val batchId: String,
    val importedCount: Int,
    val rows: List<InvitationImportCommitRow>,
)

class InvitationImportService(
    private val database: DatabaseFactory,
    private val unifiedQrService: UnifiedQrService,
    private val commerce: CommerceService,
) {
    fun commit(
        eventId: UUID,
        actor: UUID,
        requestId: String,
        request: InvitationImportCommitRequest,
    ): InvitationImportCommitResponse {
        val key = request.idempotencyKey.trim()
        if (key.isBlank() || key.length > 200) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "La clé d’idempotence est invalide.")
        val hash = sha256(request.csv)
        val preview = InvitationCsvParser.preview(request.csv)
        if (preview.rows.isEmpty() || preview.validRows != preview.totalRows) {
            throw ApiException(409, ErrorCode.VALIDATION_ERROR, "Corrigez l’aperçu avant de lancer l’import : aucune ligne invalide ou doublon n’est accepté.")
        }
        return database.transaction {
            advisoryLock(eventId, key)
            val prior = findBatch(eventId, key)
            if (prior != null) {
                if (prior.requestHash != hash) throw ApiException(409, ErrorCode.IDEMPOTENCY_CONFLICT, "Cette clé d’idempotence a déjà été utilisée avec un autre fichier.")
                return@transaction rebuildResponse(prior.batchId)
            }
            requireEvent(eventId)
            val batchId = UUID.randomUUID()
            prepareStatement(
                "INSERT INTO invitation_import_batches(id,event_id,actor_user_id,idempotency_key,request_hash,status) VALUES (?,?,?,?,?,'COMPLETED')",
            ).use {
                it.setObject(1, batchId)
                it.setObject(2, eventId)
                it.setObject(3, actor)
                it.setString(4, key)
                it.setString(5, hash)
                it.executeUpdate()
            }
            val importedRows = mutableListOf<InvitationImportCommitRow>()
            preview.rows.forEach { row ->
                val dedupeKey = dedupeKey(row)
                if (findDedupe(eventId, dedupeKey) != null) {
                    throw ApiException(409, ErrorCode.CONFLICT, "Une invitation équivalente existe déjà dans cet événement (ligne ${row.rowNumber}).")
                }
                val tableId = row.tableName?.let { tableName -> findTable(eventId, tableName) ?: throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Table introuvable pour la ligne ${row.rowNumber}.") }
                val invitationId = UUID.randomUUID()
                val qr = "import:$batchId:${row.rowNumber}" // legacy column only; UQR is the active credential.
                commerce.consume(this, organizationId(eventId), "HG-INV-SELF", 1, "invitation-import:$batchId:${row.rowNumber}")
                insertInvitation(invitationId, eventId, row, tableId, qr)
                insertGuests(invitationId, row.guestNames)
                prepareStatement("INSERT INTO access_entitlements(id,event_id,invitation_id) VALUES (?,?,?)").use {
                    it.setObject(1, UUID.randomUUID())
                    it.setObject(2, eventId)
                    it.setObject(3, invitationId)
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO invitation_dedupe_keys(event_id,dedupe_key,invitation_id) VALUES (?,?,?)").use {
                    it.setObject(1, eventId)
                    it.setString(2, dedupeKey)
                    it.setObject(3, invitationId)
                    it.executeUpdate()
                }
                prepareStatement("INSERT INTO invitation_import_rows(batch_id,row_number,row_hash,invitation_id) VALUES (?,?,?,?)").use {
                    it.setObject(1, batchId)
                    it.setInt(2, row.rowNumber)
                    it.setString(3, sha256(row.canonicalValue()))
                    it.setObject(4, invitationId)
                    it.executeUpdate()
                }
                val credential = unifiedQrService.issueInTransaction(this, eventId, invitationId, actor, requestId)
                importedRows += InvitationImportCommitRow(row.rowNumber, invitationId.toString(), credential.url)
            }
            prepareStatement("UPDATE invitation_import_batches SET imported_count=?, completed_at=CURRENT_TIMESTAMP WHERE id=?").use {
                it.setInt(1, importedRows.size)
                it.setObject(2, batchId)
                it.executeUpdate()
            }
            writeAudit(actor, "INVITATION_IMPORT_COMMITTED", "INVITATION_IMPORT", batchId, "{\"count\":${importedRows.size}}", requestId, eventId)
            InvitationImportCommitResponse(batchId.toString(), importedRows.size, importedRows)
        }
    }

    private fun Connection.rebuildResponse(batchId: UUID): InvitationImportCommitResponse {
        val rows = mutableListOf<InvitationImportCommitRow>()
        prepareStatement("SELECT r.row_number,r.invitation_id,i.event_id FROM invitation_import_rows r JOIN invitations i ON i.id=r.invitation_id WHERE r.batch_id=? ORDER BY r.row_number").use {
            it.setObject(1, batchId)
            it.executeQuery().use { result ->
                while (result.next()) {
                    val row = result.getInt(1)
                    val invitation = result.getObject(2, UUID::class.java)
                    val event = result.getObject(3, UUID::class.java)
                    val credential = unifiedQrService.issueInTransaction(this@rebuildResponse, event, invitation, null, "import-replay:$batchId")
                    rows += InvitationImportCommitRow(row, invitation.toString(), credential.url)
                }
            }
        }
        return InvitationImportCommitResponse(batchId.toString(), rows.size, rows)
    }

    private fun Connection.advisoryLock(
        eventId: UUID,
        key: String,
    ) {
        prepareStatement("SELECT pg_advisory_xact_lock(hashtextextended(?, 0))").use {
            it.setString(1, "invitation-import:$eventId:$key")
            it.executeQuery().use { rows -> rows.next() }
        }
    }

    private fun Connection.findBatch(
        eventId: UUID,
        key: String,
    ): Batch? =
        prepareStatement("SELECT id,request_hash FROM invitation_import_batches WHERE event_id=? AND idempotency_key=?").use {
            it.setObject(1, eventId)
            it.setString(2, key)
            it.executeQuery().use { rows -> if (rows.next()) Batch(rows.getObject(1, UUID::class.java), rows.getString(2)) else null }
        }

    private fun Connection.requireEvent(eventId: UUID) {
        prepareStatement("SELECT 1 FROM events WHERE id=? FOR SHARE").use {
            it.setObject(1, eventId)
            it.executeQuery().use { rows -> if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Événement introuvable.") }
        }
    }

    private fun Connection.organizationId(eventId: UUID): UUID =
        prepareStatement("SELECT organization_id FROM events WHERE id=?").use {
            it.setObject(1, eventId)
            it.executeQuery().use { rows -> if (rows.next()) rows.getObject(1, UUID::class.java) else throw ApiException(404, ErrorCode.NOT_FOUND, "Événement introuvable.") }
        }

    private fun Connection.findTable(
        eventId: UUID,
        name: String,
    ): UUID? =
        prepareStatement("SELECT id FROM event_tables WHERE event_id=? AND lower(name)=lower(?)").use {
            it.setObject(1, eventId)
            it.setString(2, name.trim())
            it.executeQuery().use { rows -> if (rows.next()) rows.getObject(1, UUID::class.java) else null }
        }

    private fun Connection.findDedupe(
        eventId: UUID,
        key: String,
    ): UUID? =
        prepareStatement("SELECT invitation_id FROM invitation_dedupe_keys WHERE event_id=? AND dedupe_key=?").use {
            it.setObject(1, eventId)
            it.setString(2, key)
            it.executeQuery().use { rows -> if (rows.next()) rows.getObject(1, UUID::class.java) else null }
        }

    private fun Connection.insertInvitation(
        id: UUID,
        eventId: UUID,
        row: InvitationImportPreviewRow,
        tableId: UUID?,
        qr: String,
    ) {
        prepareStatement("INSERT INTO invitations(id,qr_value,display_name,type,capacity,status,table_id,phone,notes,event_id) VALUES (?,?,?,?,?,'ACTIVE',?,?,?,?)").use {
            it.setObject(1, id)
            it.setString(2, qr)
            it.setString(3, row.displayName.trim())
            it.setString(4, row.type)
            it.setInt(5, row.capacity!!)
            it.setObject(6, tableId)
            it.setString(7, row.phone)
            it.setString(8, row.notes)
            it.setObject(9, eventId)
            it.executeUpdate()
        }
    }

    private fun Connection.insertGuests(
        invitationId: UUID,
        names: List<String>,
    ) {
        names.forEach { name ->
            prepareStatement("INSERT INTO guests(id,invitation_id,name) VALUES (?,?,?)").use {
                it.setObject(1, UUID.randomUUID())
                it.setObject(2, invitationId)
                it.setString(3, name.trim())
                it.executeUpdate()
            }
        }
    }

    private fun Connection.findImportInvitation(
        batchId: UUID,
        rowNumber: Int,
    ): UUID =
        prepareStatement("SELECT invitation_id FROM invitation_import_rows WHERE batch_id=? AND row_number=?").use {
            it.setObject(1, batchId)
            it.setInt(2, rowNumber)
            it.executeQuery().use { rows -> if (rows.next()) rows.getObject(1, UUID::class.java) else error("missing import row") }
        }

    private fun dedupeKey(row: InvitationImportPreviewRow): String =
        row.phone
            ?.filter(Char::isDigit)
            ?.takeIf(String::isNotBlank)
            ?.let { "phone:$it" }
            ?: "name:${row.displayName.trim().lowercase().replace(Regex("\\s+"), " ")}|guests:${row.guestNames.joinToString("|") { it.trim().lowercase().replace(Regex("\\s+"), " ") }}"

    private fun InvitationImportPreviewRow.canonicalValue(): String = listOf(displayName, type, capacity, phone, notes, tableName, guestNames.joinToString("|")).joinToString("|")

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }

    private data class Batch(
        val batchId: UUID,
        val requestHash: String,
    )
}
