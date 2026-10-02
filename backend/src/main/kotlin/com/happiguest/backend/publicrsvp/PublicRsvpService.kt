package com.happiguest.backend.publicrsvp

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

class PublicRsvpService(
    private val database: DatabaseFactory,
    private val repository: PublicRsvpRepository = PublicRsvpRepository(),
) {
    fun resolve(
        rawToken: String,
        requestId: String,
    ): PublicInvitationView =
        database.transaction {
            val access = repository.accessByToken(this, rawToken) ?: throw notFound()
            val record = available(repository.loadInvitation(this, access.accessId))
            repository.markUsed(this, access.accessId)
            record.toView()
        }

    fun read(
        accessId: UUID,
        rawToken: String,
    ): PublicRsvpResponse =
        database.transaction {
            val access = requireAccess(this, accessId, rawToken)
            available(repository.loadInvitation(this, access.accessId)).toRsvpResponse()
        }

    fun submit(
        accessId: UUID,
        rawToken: String,
        body: PublicRsvpRequest,
        idempotencyKey: String?,
        requestId: String,
    ): PublicRsvpResponse {
        val key = idempotencyKey?.trim()?.takeIf(String::isNotEmpty) ?: throw ApiException(400, ErrorCode.IDEMPOTENCY_KEY_REQUIRED, "Un identifiant d’idempotence est requis.")
        if (key.length > 200) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "L’identifiant d’idempotence est trop long.")
        val requestJson = Json.encodeToString(PublicRsvpRequest.serializer(), body)
        val requestHash = sha256(requestJson)
        return database.transaction {
            val access = requireAccess(this, accessId, rawToken)
            repository.findIdempotency(this, accessId, key)?.let { previous ->
                if (previous.requestHash != requestHash) throw ApiException(409, ErrorCode.IDEMPOTENCY_CONFLICT, "Cette clé a déjà été utilisée avec une autre réponse.")
                return@transaction Json.decodeFromString(PublicRsvpResponse.serializer(), previous.responseBody)
            }
            val record = available(repository.lockInvitation(this, access.invitationId))
            validateRsvp(record, body)
            val version = repository.saveRsvp(this, record.invitationId, body.status, encodeGuestIds(body.confirmedGuestIds), encodePreferences(body.preferences), body.expectedVersion)
            if (version < 0) throw ApiException(409, ErrorCode.CONFLICT, "La réponse a été modifiée entre-temps. Rechargez la page.")
            val response = PublicRsvpResponse(accessId.toString(), body.status, body.confirmedGuestIds, body.preferences, version)
            val responseJson = Json.encodeToString(PublicRsvpResponse.serializer(), response)
            repository.saveIdempotency(this, accessId, key, requestHash, 200, responseJson)
            writeAudit(null, "GUEST_RSVP_UPDATED", "INVITATION", record.invitationId, requestId = requestId)
            response
        }
    }

    private fun requireAccess(
        connection: java.sql.Connection,
        accessId: UUID,
        rawToken: String,
    ): InvitationAccessRecord {
        val access = repository.accessByToken(connection, rawToken) ?: throw notFound()
        if (access.accessId != accessId) throw ApiException(404, ErrorCode.INVITATION_LINK_NOT_FOUND, "Invitation introuvable.")
        return access
    }

    private fun available(record: PublicInvitationRecord?): PublicInvitationRecord {
        if (record == null) throw notFound()
        if (record.eventStatus != "ACTIVE" || record.invitationStatus in setOf("BLOCKED", "CANCELLED")) {
            throw ApiException(404, ErrorCode.INVITATION_LINK_NOT_FOUND, "Invitation introuvable.")
        }
        return record
    }

    private fun validateRsvp(
        record: PublicInvitationRecord,
        body: PublicRsvpRequest,
    ) {
        if (body.status !in setOf("ACCEPTED", "DECLINED")) throw ApiException(400, ErrorCode.INVALID_RSVP, "La réponse RSVP est invalide.")
        val allowedGuestIds = record.guests.map { it.id }.toSet()
        if (body.confirmedGuestIds.size != body.confirmedGuestIds.toSet().size || body.confirmedGuestIds.any { it !in allowedGuestIds }) {
            throw ApiException(400, ErrorCode.INVALID_RSVP, "Les invités sélectionnés sont invalides.")
        }
        if (body.status == "ACCEPTED" && body.confirmedGuestIds.isEmpty()) throw ApiException(400, ErrorCode.INVALID_RSVP, "Sélectionnez au moins un invité présent.")
        if (body.confirmedGuestIds.size > record.capacity) throw ApiException(409, ErrorCode.CAPACITY_EXCEEDED, "La capacité de l’invitation est dépassée.")
        if (!record.event.dietaryPreferencesEnabled && body.preferences.containsKey("dietary")) throw ApiException(400, ErrorCode.INVALID_RSVP, "Cette préférence n’est pas disponible.")
        if (!record.event.accessibilityPreferencesEnabled && body.preferences.containsKey("accessibility")) throw ApiException(400, ErrorCode.INVALID_RSVP, "Cette préférence n’est pas disponible.")
        val deadline = record.event.rsvpDeadline?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.getOrNull() }
        if (deadline != null && deadline.isBefore(java.time.Instant.now())) throw ApiException(409, ErrorCode.RSVP_DEADLINE_PASSED, "La date limite de réponse est dépassée.")
    }

    private fun PublicInvitationRecord.toView() = PublicInvitationView(accessId.toString(), event, displayName, capacity, guests, rsvpStatus, confirmedGuestIds, preferences)

    private fun PublicInvitationRecord.toRsvpResponse() = PublicRsvpResponse(accessId.toString(), rsvpStatus, confirmedGuestIds, preferences, version)

    private fun notFound() = ApiException(404, ErrorCode.INVITATION_LINK_NOT_FOUND, "Invitation introuvable.")

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
}
