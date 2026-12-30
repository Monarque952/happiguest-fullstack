package com.happiguest.backend.publicrsvp

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.time.OffsetDateTime
import java.util.UUID

class PublicRsvpService(
    private val database: DatabaseFactory,
    private val repository: PublicRsvpRepository = PublicRsvpRepository(),
    private val guestWebOrigin: String = "https://invite.happinesskolwezi.com",
) {
    fun getSettings(eventId: UUID): PublicEventSettingsView =
        database.transaction {
            repository.readSettings(this, eventId) ?: PublicEventSettingsView(eventId.toString())
        }

    fun updateSettings(
        eventId: UUID,
        body: PublicEventSettingsRequest,
        actor: UUID,
        requestId: String,
    ): PublicEventSettingsView {
        validateSettings(body)
        return database.transaction {
            val result = repository.upsertSettings(this, eventId, body)
            writeAudit(actor, "PUBLIC_EVENT_SETTINGS_UPDATED", "EVENT", eventId, requestId = requestId, eventId = eventId)
            result
        }
    }

    fun createGuestLink(
        eventId: UUID,
        invitationId: UUID,
        actor: UUID,
        requestId: String,
    ): PublicGuestLinkResponse =
        database.transaction {
            if (!repository.invitationIsAvailable(this, invitationId, eventId)) throw ApiException(404, ErrorCode.NOT_FOUND, "Invitation introuvable.")
            val access = repository.createAccess(this, invitationId)
            writeAudit(actor, "GUEST_LINK_CREATED", "INVITATION", invitationId, requestId = requestId, eventId = eventId)
            PublicGuestLinkResponse(access.accessId.toString(), "${guestWebOrigin.trimEnd('/')}/i/${access.rawToken}")
        }

    fun revokeGuestLink(
        eventId: UUID,
        invitationId: UUID,
        actor: UUID,
        requestId: String,
    ) {
        database.transaction {
            if (!repository.invitationBelongsToEvent(this, invitationId, eventId)) throw ApiException(404, ErrorCode.NOT_FOUND, "Invitation introuvable.")
            repository.revokeAccess(this, invitationId)
            writeAudit(actor, "GUEST_LINK_REVOKED", "INVITATION", invitationId, requestId = requestId, eventId = eventId)
        }
    }

    fun summary(eventId: UUID): PublicRsvpSummary = database.transaction { repository.rsvpSummary(this, eventId) }

    fun resolve(
        rawToken: String,
        requestId: String,
        rateKey: String = "unknown",
    ): PublicInvitationView =
        run {
            if (!database.transaction { repository.allowResolve(this, rateKey) }) {
                throw ApiException(429, ErrorCode.RATE_LIMITED, "Trop de demandes. Réessayez plus tard.")
            }
            database.transaction {
                val access = repository.accessByToken(this, rawToken) ?: throw notFound()
                val record = available(repository.loadInvitation(this, access.accessId), enforceDeadline = false)
                repository.markUsed(this, access.accessId)
                record.toView()
            }
        }

    fun read(
        accessId: UUID,
        rawToken: String,
    ): PublicRsvpResponse =
        database.transaction {
            val access = requireAccess(this, accessId, rawToken)
            available(repository.loadInvitation(this, access.accessId), enforceDeadline = false).toRsvpResponse()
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
            repository.lockIdempotency(this, accessId, key)
            repository.findIdempotency(this, accessId, key)?.let { previous ->
                if (previous.requestHash != requestHash) throw ApiException(409, ErrorCode.IDEMPOTENCY_CONFLICT, "Cette clé a déjà été utilisée avec une autre réponse.")
                return@transaction Json.decodeFromString(PublicRsvpResponse.serializer(), previous.responseBody)
            }
            val record = available(repository.lockInvitation(this, access.invitationId), enforceDeadline = false)
            validateRsvp(record, body)
            val admitted =
                prepareStatement("SELECT admitted_count FROM invitations WHERE id = ?").use {
                    it.setObject(1, record.invitationId)
                    it.executeQuery().use { rows ->
                        rows.next()
                        rows.getInt(1)
                    }
                }
            if (body.confirmedGuestIds.size < admitted) {
                throw ApiException(409, ErrorCode.CONFLICT, "La réponse ne peut pas réduire les présences déjà admises.")
            }
            val version = repository.saveRsvp(this, record.invitationId, body.status, encodeGuestIds(body.confirmedGuestIds), encodePreferences(body.preferences), body.expectedVersion, body.consentAccepted, body.consentVersion)
            if (version < 0) throw ApiException(409, ErrorCode.CONFLICT, "La réponse a été modifiée entre-temps. Rechargez la page.")
            val response = PublicRsvpResponse(accessId.toString(), body.status, body.confirmedGuestIds, body.preferences, version, body.consentAccepted, body.consentVersion)
            val responseJson = Json.encodeToString(PublicRsvpResponse.serializer(), response)
            repository.saveIdempotency(this, accessId, key, requestHash, 200, responseJson)
            writeAudit(null, "GUEST_RSVP_UPDATED", "INVITATION", record.invitationId, requestId = requestId, eventId = access.eventId)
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

    private fun available(
        record: PublicInvitationRecord?,
        enforceDeadline: Boolean = true,
    ): PublicInvitationRecord {
        if (record == null) throw notFound()
        if (record.eventStatus != "ACTIVE" || record.invitationStatus in setOf("BLOCKED", "CANCELLED")) {
            throw ApiException(404, ErrorCode.INVITATION_LINK_NOT_FOUND, "Invitation introuvable.")
        }
        val deadline = record.event.rsvpDeadline?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.getOrNull() }
        if (enforceDeadline && deadline != null && deadline.isBefore(java.time.Instant.now())) {
            throw ApiException(409, ErrorCode.RSVP_DEADLINE_PASSED, "La date limite de réponse est dépassée.")
        }
        return record
    }

    private fun validateRsvp(
        record: PublicInvitationRecord,
        body: PublicRsvpRequest,
    ) {
        if (record.event.rsvpPolicy == "NOT_REQUIRED") throw ApiException(409, ErrorCode.INVALID_RSVP, "Le RSVP n’est pas activé pour cet événement.")
        if (record.event.consentRequired && (!body.consentAccepted || body.consentVersion != record.event.consentVersion)) {
            throw ApiException(400, ErrorCode.INVALID_RSVP, "Le consentement requis est manquant ou obsolète.")
        }
        if (body.status !in setOf("ACCEPTED", "DECLINED")) throw ApiException(400, ErrorCode.INVALID_RSVP, "La réponse RSVP est invalide.")
        val allowedGuestIds = record.guests.map { it.id }.toSet()
        if (body.confirmedGuestIds.size != body.confirmedGuestIds.toSet().size || body.confirmedGuestIds.any { it !in allowedGuestIds }) {
            throw ApiException(400, ErrorCode.INVALID_RSVP, "Les invités sélectionnés sont invalides.")
        }
        if (body.status == "ACCEPTED" && body.confirmedGuestIds.isEmpty()) throw ApiException(400, ErrorCode.INVALID_RSVP, "Sélectionnez au moins un invité présent.")
        if (body.status == "DECLINED" && body.confirmedGuestIds.isNotEmpty()) throw ApiException(400, ErrorCode.INVALID_RSVP, "Une réponse négative ne peut pas confirmer d’invité.")
        if (body.confirmedGuestIds.size > record.capacity) throw ApiException(409, ErrorCode.CAPACITY_EXCEEDED, "La capacité de l’invitation est dépassée.")
        if (!record.event.dietaryPreferencesEnabled && body.preferences.containsKey("dietary")) throw ApiException(400, ErrorCode.INVALID_RSVP, "Cette préférence n’est pas disponible.")
        if (!record.event.accessibilityPreferencesEnabled && body.preferences.containsKey("accessibility")) throw ApiException(400, ErrorCode.INVALID_RSVP, "Cette préférence n’est pas disponible.")
        val deadline = record.event.rsvpDeadline?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.getOrNull() }
        if (deadline != null && deadline.isBefore(java.time.Instant.now())) throw ApiException(409, ErrorCode.RSVP_DEADLINE_PASSED, "La date limite de réponse est dépassée.")
    }

    private fun PublicInvitationRecord.toView(): PublicInvitationView {
        val deadline = event.rsvpDeadline?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.getOrNull() }
        return PublicInvitationView(
            accessId.toString(),
            event.copy(rsvpClosed = deadline?.isBefore(java.time.Instant.now()) == true),
            displayName,
            capacity,
            guests,
            rsvpStatus,
            confirmedGuestIds,
            preferences,
            sessions,
        )
    }

    private fun PublicInvitationRecord.toRsvpResponse() = PublicRsvpResponse(accessId.toString(), rsvpStatus, confirmedGuestIds, preferences, version)

    private fun notFound() = ApiException(404, ErrorCode.INVITATION_LINK_NOT_FOUND, "Invitation introuvable.")

    private fun validateSettings(body: PublicEventSettingsRequest) {
        if (body.publicTitle.orEmpty().length > 200 || body.venue.orEmpty().length > 240) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Les informations publiques sont trop longues.")
        if (body.rsvpPolicy !in setOf("NOT_REQUIRED", "OPTIONAL", "REQUIRED")) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "La politique RSVP est invalide.")
        if (body.consentRequired && body.consentVersion.isNullOrBlank()) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Une version de consentement est obligatoire.")
        body.rsvpDeadline?.let { runCatching { OffsetDateTime.parse(it) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "La date limite RSVP est invalide.") } }
    }

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
}
