package com.happiguest.backend.checkins

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.common.Role
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.invitations.operationalStatus
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.time.Instant
import java.util.UUID

class CheckInService(
    private val database: DatabaseFactory,
    private val accessControl: com.happiguest.backend.access.AccessControlService? = null,
) {
    fun refusalHistory(
        actor: UUID,
        role: Role,
        page: Int,
        size: Int,
        eventId: UUID? = null,
    ): List<RefusalHistoryDto> =
        database.transaction {
            val safeSize = size.coerceIn(1, 100)
            val filters = mutableListOf("(CAST(? AS UUID) IS NULL OR r.event_id = CAST(? AS UUID))")
            if (role == Role.AGENT) filters += "r.agent_user_id = ?"
            val sql =
                """
                SELECT r.id, r.invitation_id, r.event_id, r.qr_fingerprint, r.reason,
                       r.agent_user_id, u.display_name AS agent_name, r.device_id, r.created_at
                FROM access_refusals r
                JOIN users u ON u.id = r.agent_user_id
                WHERE ${filters.joinToString(" AND ")}
                ORDER BY r.created_at DESC, r.id DESC
                LIMIT ? OFFSET ?
                """.trimIndent()
            prepareStatement(sql).use { statement ->
                var index = 1
                statement.setObject(index++, eventId)
                statement.setObject(index++, eventId)
                if (role == Role.AGENT) statement.setObject(index++, actor)
                statement.setInt(index++, safeSize)
                statement.setInt(index, page.coerceAtLeast(0) * safeSize)
                statement.executeQuery().use { rows ->
                    buildList {
                        while (rows.next()) {
                            add(
                                RefusalHistoryDto(
                                    id = rows.getObject("id", UUID::class.java).toString(),
                                    invitationId = rows.getObject("invitation_id")?.toString(),
                                    eventId = rows.getObject("event_id")?.toString(),
                                    qrFingerprint = rows.getString("qr_fingerprint"),
                                    reason = rows.getString("reason"),
                                    agentUserId = rows.getObject("agent_user_id", UUID::class.java).toString(),
                                    agentName = rows.getString("agent_name"),
                                    deviceId = rows.getString("device_id"),
                                    createdAt = rows.getTimestamp("created_at").toInstant().toString(),
                                ),
                            )
                        }
                    }
                }
            }
        }

    fun history(
        actor: UUID,
        role: Role,
        page: Int,
        size: Int,
        eventId: UUID? = null,
    ): List<CheckInHistoryDto> =
        database.transaction {
            val result = mutableListOf<CheckInHistoryDto>()
            val safeSize = size.coerceIn(1, 100)
            val filters = mutableListOf("(CAST(? AS UUID) IS NULL OR c.event_id = CAST(? AS UUID))")
            if (role == Role.AGENT) filters += "c.agent_user_id = ?"
            val filter = " WHERE " + filters.joinToString(" AND ")
            val historySql =
                """
                SELECT c.id, c.invitation_id, c.persons_count, c.agent_user_id,
                    c.created_at, c.reversed_at, c.reverse_reason,
                    i.display_name AS invitation_name,
                    u.display_name AS agent_name,
                    t.name AS table_name
                FROM check_ins c
                JOIN invitations i ON i.id = c.invitation_id
                JOIN users u ON u.id = c.agent_user_id
                LEFT JOIN event_tables t ON t.id = i.table_id$filter
                ORDER BY c.created_at DESC
                LIMIT ? OFFSET ?
                """.trimIndent()
            prepareStatement(historySql).use { statement ->
                var index = 1
                statement.setObject(index++, eventId)
                statement.setObject(index++, eventId)
                if (role == Role.AGENT) statement.setObject(index++, actor)
                statement.setInt(index++, safeSize)
                statement.setInt(index, page.coerceAtLeast(0) * safeSize)
                statement.executeQuery().use { rows ->
                    while (rows.next()) {
                        result +=
                            CheckInHistoryDto(
                                rows.getObject("id", UUID::class.java).toString(),
                                rows.getObject("invitation_id", UUID::class.java).toString(),
                                rows.getInt("persons_count"),
                                rows.getObject("agent_user_id", UUID::class.java).toString(),
                                rows.getTimestamp("created_at").toInstant().toString(),
                                rows.getTimestamp("reversed_at")?.toInstant()?.toString(),
                                rows.getString("reverse_reason"),
                                rows.getString("invitation_name"),
                                rows.getString("agent_name"),
                                rows.getString("table_name"),
                            )
                    }
                }
            }
            result
        }

    fun checkIn(
        body: CheckInRequest,
        actor: UUID,
        requestId: String,
        eventId: UUID? = null,
    ): CheckInResponse =
        database.transaction {
            if (body.persons <= 0) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Le nombre de personnes doit être positif.")
            val invitationId = parseUuidOrThrow(body.invitationId, "invitationId")
            val invitation =
                lockInvitation(invitationId, eventId) ?: throw ApiException(404, ErrorCode.UNKNOWN_INVITATION, "Invitation introuvable.")
            if (body.sessionId != null || body.gateId != null || body.qrContent != null) {
                accessControl?.requireContext(this, eventId ?: throw ApiException(400, ErrorCode.EVENT_CONTEXT_REQUIRED, "Événement requis."), invitationId, body.qrContent, body.sessionId, body.gateId)
                    ?: throw ApiException(500, ErrorCode.INTERNAL_ERROR, "Contrôle d’accès indisponible.")
            }
            val key = body.clientRequestId
            val requestHash = requestHash(body)
            if (key != null) {
                reserveIdempotency(key, actor, "CHECK_IN", requestHash)?.let {
                    return@transaction Json.decodeFromString<CheckInResponse>(it)
                }
            }
            val rsvp =
                prepareStatement("SELECT status, jsonb_array_length(confirmed_guest_ids) AS confirmed FROM invitation_rsvp WHERE invitation_id = ?").use {
                    it.setObject(1, invitationId)
                    it.executeQuery().use { rows -> if (rows.next()) rows.getString("status") to rows.getInt("confirmed") else null }
                }
            if (rsvp?.first == "DECLINED") throw ApiException(409, ErrorCode.CANCELLED, "La présence a été refusée pour cette invitation.")
            if (rsvp?.first == "ACCEPTED" && body.persons > rsvp.second - invitation.admitted) {
                throw ApiException(409, ErrorCode.CAPACITY_EXCEEDED, "Le nombre de présences confirmées est dépassé.")
            }
            if (invitation.status == "BLOCKED") throw ApiException(409, ErrorCode.BLOCKED, "Invitation bloquée.")
            if (invitation.status == "CANCELLED") throw ApiException(409, ErrorCode.CANCELLED, "Invitation annulée.")
            if (invitation.admitted >= invitation.capacity) throw ApiException(409, ErrorCode.ALREADY_USED, "Invitation déjà utilisée.")
            if (body.persons >
                invitation.capacity - invitation.admitted
            ) {
                throw ApiException(409, ErrorCode.CAPACITY_EXCEEDED, "Capacité restante insuffisante.")
            }
            val checkInId = UUID.randomUUID()
            prepareStatement(
                "INSERT INTO check_ins(id, invitation_id, persons_count, agent_user_id, device_id, client_request_id, event_id, session_id, gate_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            ).use {
                it.setObject(1, checkInId)
                it.setObject(2, invitationId)
                it.setInt(3, body.persons)
                it.setObject(4, actor)
                it.setString(5, body.deviceId)
                it.setString(6, key)
                it.setObject(7, eventId)
                it.setObject(8, body.sessionId?.let { value -> parseUuidOrThrow(value, "sessionId") })
                it.setObject(9, body.gateId?.let { value -> parseUuidOrThrow(value, "gateId") })
                it.executeUpdate()
            }
            val admitted = invitation.admitted + body.persons
            val newStatus = operationalStatus(admitted, invitation.capacity)
            prepareStatement("UPDATE invitations SET admitted_count = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setInt(1, admitted)
                it.setString(2, newStatus)
                it.setObject(3, invitationId)
                it.executeUpdate()
            }
            writeAudit(actor, "CHECKIN_CREATED", "CHECK_IN", checkInId, requestId = requestId, eventId = eventId)
            val response =
                CheckInResponse(
                    checkInId.toString(),
                    invitationId.toString(),
                    body.persons,
                    admitted,
                    invitation.capacity - admitted,
                    newStatus,
                    Instant.now().toString(),
                )
            if (key != null) storeIdempotency(key, actor, "CHECK_IN", requestHash, Json.encodeToString(response))
            response
        }

    fun reverse(
        id: UUID,
        reason: String,
        actor: UUID,
        requestId: String,
        eventId: UUID? = null,
    ) = database.transaction {
        if (reason.isBlank()) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "La raison du reverse est obligatoire.")
        val check =
            prepareStatement("SELECT invitation_id, persons_count, reversed_at, event_id FROM check_ins WHERE id = ? AND (CAST(? AS UUID) IS NULL OR event_id = CAST(? AS UUID)) FOR UPDATE").use { statement ->
                statement.setObject(1, id)
                statement.setObject(2, eventId)
                statement.setObject(3, eventId)
                statement.executeQuery().use { rows ->
                    if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Check-in introuvable.")
                    Triple(
                        rows.getObject("invitation_id", UUID::class.java),
                        rows.getInt("persons_count"),
                        rows.getTimestamp("reversed_at"),
                    )
                }
            }
        if (check.third != null) throw ApiException(409, ErrorCode.CONFLICT, "Ce check-in est déjà reversé.")
        val invitation =
            lockInvitation(check.first, eventId)
                ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Invitation introuvable.")
        val admitted = invitation.admitted - check.second
        if (admitted < 0) throw ApiException(409, ErrorCode.CONFLICT, "Compteur d'admission incohérent.")
        val status =
            if (invitation.status == "BLOCKED" || invitation.status == "CANCELLED") {
                invitation.status
            } else {
                operationalStatus(admitted, invitation.capacity)
            }
        prepareStatement("UPDATE check_ins SET reversed_at = CURRENT_TIMESTAMP, reversed_by = ?, reverse_reason = ? WHERE id = ?").use {
            it.setObject(1, actor)
            it.setString(2, reason)
            it.setObject(3, id)
            it.executeUpdate()
        }
        prepareStatement("UPDATE invitations SET admitted_count = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
            it.setInt(1, admitted)
            it.setString(2, status)
            it.setObject(3, check.first)
            it.executeUpdate()
        }
        writeAudit(actor, "CHECKIN_REVERSED", "CHECK_IN", id, "{\"reason\":${Json.encodeToString(reason)}}", requestId, eventId)
    }

    fun refusal(
        body: RefusalRequest,
        actor: UUID,
        requestId: String,
        eventId: UUID? = null,
    ): RefusalResponse =
        database.transaction {
            if (body.reason.isBlank()) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "La raison du refus est obligatoire.")
            val invitationId = body.invitationId?.let { parseUuidOrThrow(it, "invitationId") }
            if (invitationId != null && eventId != null && lockInvitation(invitationId, eventId) == null) {
                throw ApiException(404, ErrorCode.NOT_FOUND, "Invitation introuvable pour cet Invitation introuvable pour cet événement..")
            }
            val key = body.clientRequestId
            val requestHash = requestHash(body)
            if (key != null) {
                reserveIdempotency(key, actor, "ACCESS_REFUSAL", requestHash)?.let {
                    return@transaction Json.decodeFromString<RefusalResponse>(it)
                }
            }
            val id = UUID.randomUUID()
            val fingerprint = body.qrValue?.let(::sha256)
            prepareStatement(
                "INSERT INTO access_refusals(id, invitation_id, qr_fingerprint, reason, agent_user_id, device_id, client_request_id, event_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            ).use {
                it.setObject(1, id)
                it.setObject(2, invitationId)
                it.setString(3, fingerprint)
                it.setString(4, body.reason)
                it.setObject(5, actor)
                it.setString(6, body.deviceId)
                it.setString(7, body.clientRequestId)
                it.setObject(8, eventId)
                it.executeUpdate()
            }
            writeAudit(actor, "ACCESS_REFUSAL", "ACCESS_REFUSAL", id, requestId = requestId, eventId = eventId)
            val response = RefusalResponse(id.toString(), Instant.now().toString())
            if (key != null) storeIdempotency(key, actor, "ACCESS_REFUSAL", requestHash, Json.encodeToString(response))
            response
        }

    private fun java.sql.Connection.lockInvitation(
        id: UUID,
        eventId: UUID? = null,
    ): InvitationLock? =
        prepareStatement(
            "SELECT status, capacity, admitted_count FROM invitations WHERE id = ? AND (CAST(? AS UUID) IS NULL OR event_id = CAST(? AS UUID)) FOR UPDATE",
        ).use { statement ->
            statement.setObject(1, id)
            statement.setObject(2, eventId)
            statement.setObject(3, eventId)
            statement.executeQuery().use { rows ->
                if (rows.next()) InvitationLock(rows.getString("status"), rows.getInt("capacity"), rows.getInt("admitted_count")) else null
            }
        }

    private fun java.sql.Connection.reserveIdempotency(
        key: String,
        actor: UUID,
        operation: String,
        requestHash: String,
    ): String? {
        if (key.isBlank() || key.length > 200) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Idempotency-Key invalide.")
        }
        prepareStatement(
            "DELETE FROM idempotency_keys WHERE key = ? AND user_id = ? AND operation = ? AND expires_at <= CURRENT_TIMESTAMP",
        ).use {
            it.setString(1, key)
            it.setObject(2, actor)
            it.setString(3, operation)
            it.executeUpdate()
        }
        prepareStatement(
            "INSERT INTO idempotency_keys(key, user_id, operation, request_hash, response_status, response_body, expires_at) VALUES (?, ?, ?, ?, 102, '{}'::jsonb, CURRENT_TIMESTAMP + INTERVAL '24 hours') ON CONFLICT (key, user_id, operation) DO NOTHING",
        ).use {
            it.setString(1, key)
            it.setObject(2, actor)
            it.setString(3, operation)
            it.setString(4, requestHash)
            it.executeUpdate()
        }
        return prepareStatement(
            "SELECT request_hash, response_status, response_body::text FROM idempotency_keys WHERE key = ? AND user_id = ? AND operation = ? FOR UPDATE",
        ).use { statement ->
            statement.setString(1, key)
            statement.setObject(2, actor)
            statement.setString(3, operation)
            statement.executeQuery().use { rows ->
                rows.next()
                if (rows.getString("request_hash") != requestHash) {
                    throw ApiException(409, ErrorCode.IDEMPOTENCY_CONFLICT, "La clé d'idempotence a déjà été utilisée avec un autre payload.")
                }
                if (rows.getInt("response_status") == 200) rows.getString("response_body") else null
            }
        }
    }

    private fun java.sql.Connection.storeIdempotency(
        key: String,
        actor: UUID,
        operation: String,
        requestHash: String,
        response: String,
    ) {
        prepareStatement(
            "UPDATE idempotency_keys SET request_hash = ?, response_status = 200, response_body = ?::jsonb WHERE key = ? AND user_id = ? AND operation = ?",
        ).use {
            it.setString(1, requestHash)
            it.setString(2, response)
            it.setString(3, key)
            it.setObject(4, actor)
            it.setString(5, operation)
            it.executeUpdate()
        }
    }

    private fun requestHash(body: CheckInRequest): String = sha256("${body.invitationId}|${body.persons}|${body.deviceId}")

    private fun requestHash(body: RefusalRequest): String = sha256("${body.invitationId}|${body.qrValue}|${body.reason}|${body.deviceId}")

    private fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") {
            "%02x".format(it)
        }

    private data class InvitationLock(
        val status: String,
        val capacity: Int,
        val admitted: Int,
    )
}
