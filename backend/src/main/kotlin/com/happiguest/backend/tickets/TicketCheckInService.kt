package com.happiguest.backend.tickets

import com.happiguest.backend.access.AccessControlService
import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.time.Instant
import java.util.UUID

class TicketCheckInService(
    private val database: DatabaseFactory,
    private val accessControl: AccessControlService,
) {
    fun checkIn(
        eventId: UUID,
        ticketId: UUID,
        actor: UUID,
        sessionId: String?,
        gateId: String?,
        deviceId: String?,
        clientRequestId: String?,
        requestId: String,
    ): TicketCheckInResponse =
        database.transaction {
            if (clientRequestId != null && clientRequestId.length !in 1..160) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Identifiant client invalide.")
            if (clientRequestId != null) {
                prepareStatement("SELECT id,created_at FROM ticket_check_ins WHERE agent_user_id=? AND client_request_id=?").use {
                    it.setObject(1, actor)
                    it.setString(2, clientRequestId)
                    it.executeQuery().use { rows ->
                        if (rows.next()) return@transaction TicketCheckInResponse(rows.getObject(1, UUID::class.java).toString(), ticketId.toString(), "ADMITTED", rows.getTimestamp(2).toInstant().toString())
                    }
                }
            }
            prepareStatement("SELECT status FROM event_tickets WHERE id=? AND event_id=? FOR UPDATE").use {
                it.setObject(1, ticketId)
                it.setObject(2, eventId)
                it.executeQuery().use { rows ->
                    if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Billet introuvable.")
                    if (rows.getString(1) != "ISSUED") throw ApiException(409, ErrorCode.INVITATION_NOT_AVAILABLE, "Billet déjà utilisé, annulé ou révoqué.")
                }
            }
            accessControl.requireTicketContext(this, eventId, ticketId, sessionId, gateId)
            val id = UUID.randomUUID()
            prepareStatement("INSERT INTO ticket_check_ins(id,ticket_id,event_id,agent_user_id,session_id,gate_id,device_id,client_request_id) VALUES (?,?,?,?,?,?,?,?)").use {
                it.setObject(1, id)
                it.setObject(2, ticketId)
                it.setObject(3, eventId)
                it.setObject(4, actor)
                it.setObject(5, sessionId?.let(UUID::fromString))
                it.setObject(6, gateId?.let(UUID::fromString))
                it.setString(7, deviceId)
                it.setString(8, clientRequestId)
                it.executeUpdate()
            }
            prepareStatement("UPDATE event_tickets SET status='USED',used_at=CURRENT_TIMESTAMP WHERE id=?").use {
                it.setObject(1, ticketId)
                it.executeUpdate()
            }
            writeAudit(actor, "TICKET_CHECKED_IN", "TICKET", ticketId, requestId = requestId, eventId = eventId)
            TicketCheckInResponse(id.toString(), ticketId.toString(), "ADMITTED", Instant.now().toString())
        }
}
