package com.happiguest.backend.checkins

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.time.Instant
import java.util.UUID

class CheckInService(
    private val database: DatabaseFactory,
) {
    fun history(
        page: Int,
        size: Int,
    ): List<CheckInHistoryDto> =
        database.transaction {
            val result = mutableListOf<CheckInHistoryDto>()
            val safeSize = size.coerceIn(1, 100)
            prepareStatement("SELECT id, invitation_id, persons_count, agent_user_id, created_at, reversed_at, reverse_reason FROM check_ins ORDER BY created_at DESC LIMIT ? OFFSET ?").use { statement ->
                statement.setInt(1, safeSize)
                statement.setInt(2, page.coerceAtLeast(0) * safeSize)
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
    ): CheckInResponse =
        database.transaction {
            if (body.persons <= 0) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Le nombre de personnes doit être positif.")
            val invitationId = parseId(body.invitationId)
            val key = body.clientRequestId
            if (key != null) {
                val existing = findIdempotency(key, actor, "CHECK_IN")
                if (existing != null) {
                    if (existing.first !=
                        requestHash(body)
                    ) {
                        throw ApiException(
                            409,
                            ErrorCode.IDEMPOTENCY_CONFLICT,
                            "La clé d'idempotence a déjà été utilisée avec un autre payload.",
                        )
                    }
                    return@transaction Json.decodeFromString<CheckInResponse>(existing.second)
                }
            }
            val invitation =
                lockInvitation(invitationId) ?: throw ApiException(404, ErrorCode.UNKNOWN_INVITATION, "Invitation introuvable.")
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
                "INSERT INTO check_ins(id, invitation_id, persons_count, agent_user_id, device_id, client_request_id) VALUES (?, ?, ?, ?, ?, ?)",
            ).use {
                it.setObject(1, checkInId)
                it.setObject(2, invitationId)
                it.setInt(3, body.persons)
                it.setObject(4, actor)
                it.setString(5, body.deviceId)
                it.setString(6, key)
                it.executeUpdate()
            }
            val admitted = invitation.admitted + body.persons
            val newStatus =
                when {
                    admitted >= invitation.capacity -> "USED"
                    admitted > 0 -> "PARTIALLY_USED"
                    else -> "ACTIVE"
                }
            prepareStatement("UPDATE invitations SET admitted_count = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setInt(1, admitted)
                it.setString(2, newStatus)
                it.setObject(3, invitationId)
                it.executeUpdate()
            }
            writeAudit(actor, "CHECKIN_CREATED", "CHECK_IN", checkInId, requestId = requestId)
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
            if (key != null) storeIdempotency(key, actor, "CHECK_IN", requestHash(body), Json.encodeToString(response))
            response
        }

    fun reverse(
        id: UUID,
        reason: String,
        actor: UUID,
        requestId: String,
    ) = database.transaction {
        if (reason.isBlank()) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "La raison du reverse est obligatoire.")
        val check =
            prepareStatement("SELECT invitation_id, persons_count, reversed_at FROM check_ins WHERE id = ? FOR UPDATE").use { statement ->
                statement.setObject(1, id)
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
        val invitation = lockInvitation(check.first) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Invitation introuvable.")
        val admitted = invitation.admitted - check.second
        if (admitted < 0) throw ApiException(409, ErrorCode.CONFLICT, "Compteur d'admission incohérent.")
        val status =
            when {
                invitation.status == "BLOCKED" || invitation.status == "CANCELLED" -> invitation.status
                admitted >= invitation.capacity -> "USED"
                admitted > 0 -> "PARTIALLY_USED"
                else -> "ACTIVE"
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
        writeAudit(actor, "CHECKIN_REVERSED", "CHECK_IN", id, "{\"reason\":${Json.encodeToString(reason)}}", requestId)
    }

    fun refusal(
        body: RefusalRequest,
        actor: UUID,
        requestId: String,
    ): RefusalResponse =
        database.transaction {
            if (body.reason.isBlank()) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "La raison du refus est obligatoire.")
            if (body.clientRequestId != null) {
                prepareStatement("SELECT id, created_at FROM access_refusals WHERE agent_user_id = ? AND client_request_id = ?").use { statement ->
                    statement.setObject(1, actor)
                    statement.setString(2, body.clientRequestId)
                    statement.executeQuery().use { rows ->
                        if (rows.next()) {
                            return@transaction RefusalResponse(
                                rows.getObject("id", UUID::class.java).toString(),
                                rows.getTimestamp("created_at").toInstant().toString(),
                            )
                        }
                    }
                }
            }
            val id = UUID.randomUUID()
            val invitationId = body.invitationId?.let(::parseId)
            val fingerprint = body.qrValue?.let(::sha256)
            prepareStatement(
                "INSERT INTO access_refusals(id, invitation_id, qr_fingerprint, reason, agent_user_id, device_id, client_request_id) VALUES (?, ?, ?, ?, ?, ?, ?)",
            ).use {
                it.setObject(1, id)
                it.setObject(2, invitationId)
                it.setString(3, fingerprint)
                it.setString(4, body.reason)
                it.setObject(5, actor)
                it.setString(6, body.deviceId)
                it.setString(7, body.clientRequestId)
                it.executeUpdate()
            }
            writeAudit(actor, "ACCESS_REFUSAL", "ACCESS_REFUSAL", id, requestId = requestId)
            RefusalResponse(id.toString(), Instant.now().toString())
        }

    private fun java.sql.Connection.lockInvitation(id: UUID): InvitationLock? =
        prepareStatement("SELECT status, capacity, admitted_count FROM invitations WHERE id = ? FOR UPDATE").use { statement ->
            statement.setObject(1, id)
            statement.executeQuery().use { rows ->
                if (rows.next()) InvitationLock(rows.getString("status"), rows.getInt("capacity"), rows.getInt("admitted_count")) else null
            }
        }

    private fun java.sql.Connection.findIdempotency(
        key: String,
        actor: UUID,
        operation: String,
    ): Pair<String, String>? =
        prepareStatement(
            "SELECT request_hash, response_body::text FROM idempotency_keys WHERE key = ? AND user_id = ? AND operation = ? AND expires_at > CURRENT_TIMESTAMP FOR UPDATE",
        ).use { statement ->
            statement.setString(1, key)
            statement.setObject(2, actor)
            statement.setString(3, operation)
            statement.executeQuery().use { rows -> if (rows.next()) rows.getString(1) to rows.getString(2) else null }
        }

    private fun java.sql.Connection.storeIdempotency(
        key: String,
        actor: UUID,
        operation: String,
        requestHash: String,
        response: String,
    ) {
        prepareStatement(
            "INSERT INTO idempotency_keys(key, user_id, operation, request_hash, response_status, response_body, expires_at) VALUES (?, ?, ?, ?, 200, ?::jsonb, CURRENT_TIMESTAMP + INTERVAL '24 hours')",
        ).use {
            it.setString(1, key)
            it.setObject(2, actor)
            it.setString(3, operation)
            it.setString(4, requestHash)
            it.setString(5, response)
            it.executeUpdate()
        }
    }

    private fun requestHash(body: CheckInRequest): String = sha256("${body.invitationId}|${body.persons}|${body.deviceId}")

    private fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") {
            "%02x".format(it)
        }

    private fun parseId(value: String): UUID =
        runCatching {
            UUID.fromString(value)
        }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Identifiant UUID invalide.") }

    private data class InvitationLock(
        val status: String,
        val capacity: Int,
        val admitted: Int,
    )
}
