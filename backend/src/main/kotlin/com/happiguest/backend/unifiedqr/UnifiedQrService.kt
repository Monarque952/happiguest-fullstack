package com.happiguest.backend.unifiedqr

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.publicrsvp.InvitationAccessToken
import java.sql.Connection
import java.util.UUID

class UnifiedQrService(
    private val database: DatabaseFactory,
    private val guestWebOrigin: String,
    private val crypto: UnifiedQrCrypto,
) {
    fun issue(
        eventId: UUID,
        invitationId: UUID,
        actor: UUID,
        requestId: String,
        rotate: Boolean = false,
    ): UnifiedQrCredentialResponse =
        database.transaction {
            issueInTransaction(this, eventId, invitationId, actor, requestId, rotate)
        }

    fun issueInTransaction(
        connection: Connection,
        eventId: UUID,
        invitationId: UUID,
        actor: UUID?,
        requestId: String,
        rotate: Boolean = false,
    ): UnifiedQrCredentialResponse =
        with(connection) {
            lockInvitation(eventId, invitationId)
            val existing = activeCredential(invitationId)
            if (existing != null && !rotate) {
                val raw = runCatching { crypto.decrypt(existing.tokenCiphertext) }.getOrElse { throw configurationError() }
                return@with response(existing.credentialId, invitationId, raw, existing.version, rotated = false)
            }
            if (existing != null) {
                revokeCredential(existing.accessId)
            }
            val generated = InvitationAccessToken.generate()
            val credentialId = UUID.randomUUID()
            val version = (existing?.version ?: 0) + 1
            val accessId = UUID.randomUUID()
            prepareStatement(
                "INSERT INTO invitation_access_tokens(access_id, invitation_id, token_hash, token_kind) VALUES (?, ?, ?, 'UQR')",
            ).use {
                it.setObject(1, accessId)
                it.setObject(2, invitationId)
                it.setString(3, generated.hash)
                it.executeUpdate()
            }
            prepareStatement(
                "INSERT INTO unified_invitation_credentials(credential_id, invitation_id, access_id, token_hash, token_ciphertext, credential_version, rotated_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
            ).use {
                it.setObject(1, credentialId)
                it.setObject(2, invitationId)
                it.setObject(3, accessId)
                it.setString(4, generated.hash)
                it.setString(5, crypto.encrypt(generated.raw))
                it.setInt(6, version)
                if (existing == null) it.setObject(7, null) else it.setObject(7, java.sql.Timestamp.from(java.time.Instant.now()))
                it.executeUpdate()
            }
            writeAudit(actor, if (existing == null) "UQR_ISSUED" else "UQR_ROTATED", "INVITATION", invitationId, requestId = requestId, eventId = eventId)
            response(credentialId, invitationId, generated.raw, version, rotated = existing != null)
        }

    private fun Connection.lockInvitation(
        eventId: UUID,
        invitationId: UUID,
    ) {
        prepareStatement("SELECT id FROM invitations WHERE id = ? AND event_id = ? AND status NOT IN ('BLOCKED', 'CANCELLED') FOR UPDATE").use {
            it.setObject(1, invitationId)
            it.setObject(2, eventId)
            it.executeQuery().use { rows -> if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Invitation introuvable.") }
        }
    }

    private fun Connection.activeCredential(invitationId: UUID): CredentialRow? =
        prepareStatement("SELECT credential_id, access_id, token_ciphertext, credential_version FROM unified_invitation_credentials WHERE invitation_id = ? AND revoked_at IS NULL FOR UPDATE").use {
            it.setObject(1, invitationId)
            it.executeQuery().use { rows ->
                if (!rows.next()) null else CredentialRow(rows.getObject(1, UUID::class.java), rows.getObject(2, UUID::class.java), rows.getString(3), rows.getInt(4))
            }
        }

    private fun Connection.revokeCredential(accessId: UUID) {
        prepareStatement("UPDATE unified_invitation_credentials SET revoked_at = CURRENT_TIMESTAMP WHERE access_id = ? AND revoked_at IS NULL").use {
            it.setObject(1, accessId)
            it.executeUpdate()
        }
        prepareStatement("UPDATE invitation_access_tokens SET revoked_at = CURRENT_TIMESTAMP WHERE access_id = ? AND revoked_at IS NULL").use {
            it.setObject(1, accessId)
            it.executeUpdate()
        }
    }

    private fun response(
        credentialId: UUID,
        invitationId: UUID,
        raw: String,
        version: Int,
        rotated: Boolean,
    ) = UnifiedQrCredentialResponse(credentialId.toString(), invitationId.toString(), "${guestWebOrigin.trimEnd('/')}/i/$raw", version, rotated)

    private fun configurationError() = ApiException(503, ErrorCode.INTERNAL_ERROR, "Le credential d'invitation n'est pas disponible.")

    private data class CredentialRow(
        val credentialId: UUID,
        val accessId: UUID,
        val tokenCiphertext: String,
        val version: Int,
    )
}
