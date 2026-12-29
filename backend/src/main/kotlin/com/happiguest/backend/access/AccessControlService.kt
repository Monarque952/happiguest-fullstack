package com.happiguest.backend.access

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.publicrsvp.InvitationAccessToken
import java.net.URI
import java.sql.Connection
import java.util.UUID

class AccessControlService(
    private val database: DatabaseFactory,
    private val guestWebOrigin: String,
) {
    fun listZones(eventId: UUID): List<AccessZone> = database.transaction { readZones(eventId) }

    fun createZone(
        eventId: UUID,
        name: String,
        actor: UUID,
        requestId: String,
    ): AccessZone =
        database.transaction {
            val clean = name.trim()
            if (clean.isBlank() || clean.length > 160) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Nom de zone invalide.")
            val id = UUID.randomUUID()
            try {
                prepareStatement("INSERT INTO access_zones(id,event_id,name) VALUES (?,?,?)").use {
                    it.setObject(1, id)
                    it.setObject(2, eventId)
                    it.setString(3, clean)
                    it.executeUpdate()
                }
            } catch (error: java.sql.SQLException) {
                if (error.sqlState == "23505") throw ApiException(409, ErrorCode.CONFLICT, "Cette zone existe déjà pour l’événement.")
                throw error
            }
            writeAudit(actor, "ACCESS_ZONE_CREATED", "ACCESS_ZONE", id, requestId = requestId, eventId = eventId)
            readZone(eventId, id)!!
        }

    fun createGate(
        eventId: UUID,
        zoneId: UUID,
        name: String,
        actor: UUID,
        requestId: String,
    ): AccessGate =
        database.transaction {
            val clean = name.trim()
            if (clean.isBlank() || clean.length > 160) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Nom de porte invalide.")
            requireZone(eventId, zoneId)
            val id = UUID.randomUUID()
            try {
                prepareStatement("INSERT INTO access_gates(id,zone_id,name) VALUES (?,?,?)").use {
                    it.setObject(1, id)
                    it.setObject(2, zoneId)
                    it.setString(3, clean)
                    it.executeUpdate()
                }
            } catch (error: java.sql.SQLException) {
                if (error.sqlState == "23505") throw ApiException(409, ErrorCode.CONFLICT, "Cette porte existe déjà dans la zone.")
                throw error
            }
            writeAudit(actor, "ACCESS_GATE_CREATED", "ACCESS_GATE", id, requestId = requestId, eventId = eventId)
            readGate(zoneId, id)!!
        }

    fun assignSession(
        eventId: UUID,
        invitationId: UUID,
        sessionId: UUID,
        actor: UUID,
        requestId: String,
    ) = database.transaction {
        val entitlement =
            prepareStatement("SELECT id FROM access_entitlements WHERE event_id=? AND invitation_id=? FOR UPDATE").use {
                it.setObject(1, eventId)
                it.setObject(2, invitationId)
                it.executeQuery().use { rows ->
                    if (rows.next()) rows.getObject(1, UUID::class.java) else throw ApiException(404, ErrorCode.NOT_FOUND, "Droit d’accès introuvable.")
                }
            }
        prepareStatement("SELECT 1 FROM event_sessions WHERE id=? AND event_id=?").use {
            it.setObject(1, sessionId)
            it.setObject(2, eventId)
            it.executeQuery().use { rows ->
                if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Session introuvable pour cet événement.")
            }
        }
        prepareStatement("INSERT INTO access_entitlement_sessions(entitlement_id,session_id) VALUES (?,?) ON CONFLICT DO NOTHING").use {
            it.setObject(1, entitlement)
            it.setObject(2, sessionId)
            it.executeUpdate()
        }
        writeAudit(actor, "ACCESS_SESSION_ASSIGNED", "ACCESS_ENTITLEMENT", entitlement, requestId = requestId, eventId = eventId)
    }

    fun updateZone(
        eventId: UUID,
        zoneId: UUID,
        request: UpdateAccessPolicyRequest,
        actor: UUID,
        requestId: String,
    ): AccessZone =
        database.transaction {
            requireZone(eventId, zoneId)
            val name = request.name?.trim()?.takeIf(String::isNotBlank)
            val status = request.status?.uppercase()?.also { if (it !in setOf("ACTIVE", "INACTIVE")) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Statut de zone invalide.") }
            if (name == null && status == null) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Aucune modification fournie.")
            try {
                prepareStatement("UPDATE access_zones SET name=COALESCE(?,name), status=COALESCE(?,status), updated_at=CURRENT_TIMESTAMP WHERE id=? AND event_id=?").use {
                    it.setString(1, name)
                    it.setString(2, status)
                    it.setObject(3, zoneId)
                    it.setObject(4, eventId)
                    it.executeUpdate()
                }
            } catch (error: java.sql.SQLException) {
                if (error.sqlState == "23505") throw ApiException(409, ErrorCode.CONFLICT, "Cette zone existe déjà pour l’événement.")
                throw error
            }
            writeAudit(actor, "ACCESS_ZONE_UPDATED", "ACCESS_ZONE", zoneId, requestId = requestId, eventId = eventId)
            readZone(eventId, zoneId)!!
        }

    fun updateGate(
        eventId: UUID,
        zoneId: UUID,
        gateId: UUID,
        request: UpdateAccessPolicyRequest,
        actor: UUID,
        requestId: String,
    ): AccessGate =
        database.transaction {
            requireZone(eventId, zoneId)
            val name = request.name?.trim()?.takeIf(String::isNotBlank)
            val status = request.status?.uppercase()?.also { if (it !in setOf("ACTIVE", "INACTIVE")) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Statut de porte invalide.") }
            if (name == null && status == null) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Aucune modification fournie.")
            try {
                prepareStatement("UPDATE access_gates SET name=COALESCE(?,name), status=COALESCE(?,status), updated_at=CURRENT_TIMESTAMP WHERE id=? AND zone_id=?").use {
                    it.setString(1, name)
                    it.setString(2, status)
                    it.setObject(3, gateId)
                    it.setObject(4, zoneId)
                    if (it.executeUpdate() == 0) throw ApiException(404, ErrorCode.NOT_FOUND, "Porte introuvable.")
                }
            } catch (error: java.sql.SQLException) {
                if (error.sqlState == "23505") throw ApiException(409, ErrorCode.CONFLICT, "Cette porte existe déjà dans la zone.")
                throw error
            }
            writeAudit(actor, "ACCESS_GATE_UPDATED", "ACCESS_GATE", gateId, requestId = requestId, eventId = eventId)
            readGate(zoneId, gateId)!!
        }

    fun deleteZone(
        eventId: UUID,
        zoneId: UUID,
        actor: UUID,
        requestId: String,
    ) = database.transaction {
        requireZone(eventId, zoneId)
        try {
            prepareStatement("DELETE FROM access_zones WHERE id=? AND event_id=?").use {
                it.setObject(1, zoneId)
                it.setObject(2, eventId)
                it.executeUpdate()
            }
        } catch (error: java.sql.SQLException) {
            if (error.sqlState == "23503") throw ApiException(409, ErrorCode.CONFLICT, "Cette zone est encore référencée par des admissions.")
            throw error
        }
        writeAudit(actor, "ACCESS_ZONE_DELETED", "ACCESS_ZONE", zoneId, requestId = requestId, eventId = eventId)
    }

    fun deleteGate(
        eventId: UUID,
        zoneId: UUID,
        gateId: UUID,
        actor: UUID,
        requestId: String,
    ) = database.transaction {
        requireZone(eventId, zoneId)
        try {
            prepareStatement("DELETE FROM access_gates WHERE id=? AND zone_id=?").use {
                it.setObject(1, gateId)
                it.setObject(2, zoneId)
                it.executeUpdate().also { count ->
                    if (count ==
                        0
                    ) {
                        throw ApiException(404, ErrorCode.NOT_FOUND, "Porte introuvable.")
                    }
                }
            }
        } catch (error: java.sql.SQLException) {
            if (error.sqlState == "23503") throw ApiException(409, ErrorCode.CONFLICT, "Cette porte est encore référencée par des admissions.")
            throw error
        }
        writeAudit(actor, "ACCESS_GATE_DELETED", "ACCESS_GATE", gateId, requestId = requestId, eventId = eventId)
    }

    fun resolve(
        eventId: UUID,
        body: AccessResolveRequest,
    ): AccessDecision =
        database.transaction {
            val invitationId = runCatching { resolveInvitation(this, eventId, body.qrContent) }.getOrNull()
            if (invitationId != null) {
                evaluate(eventId, invitationId, body.sessionId, body.gateId)
            } else {
                val ticketId = resolveTicket(this, eventId, body.qrContent)
                evaluateTicket(eventId, ticketId, body.sessionId, body.gateId)
            }
        }

    fun requireTicketContext(
        connection: Connection,
        eventId: UUID,
        ticketId: UUID,
        sessionId: String?,
        gateId: String?,
    ) {
        connection.prepareStatement("SELECT 1 FROM event_tickets WHERE id=? AND event_id=? AND status='ISSUED' FOR SHARE").use {
            it.setObject(1, ticketId)
            it.setObject(2, eventId)
            it.executeQuery().use { rows -> if (!rows.next()) throw ApiException(409, ErrorCode.INVITATION_NOT_AVAILABLE, "Billet absent, utilisé ou révoqué.") }
        }
        validateTicketContext(connection, eventId, sessionId, gateId)
    }

    fun requireContext(
        connection: Connection,
        eventId: UUID,
        invitationId: UUID,
        qrContent: String?,
        sessionId: String?,
        gateId: String?,
    ) {
        if (!qrContent.isNullOrBlank() && resolveInvitation(connection, eventId, qrContent) != invitationId) {
            throw ApiException(409, ErrorCode.ACCESS_MISMATCH, "Le QR ne correspond pas à l’invitation demandée.")
        }
        val decision = connection.evaluate(eventId, invitationId, sessionId, gateId)
        if (decision.decision != "ADMIT") throw ApiException(409, ErrorCode.INVITATION_NOT_AVAILABLE, decision.reason ?: "Accès refusé.")
    }

    private fun Connection.evaluate(
        eventId: UUID,
        invitationId: UUID,
        sessionId: String?,
        gateId: String?,
    ): AccessDecision {
        val invitation =
            prepareStatement("SELECT display_name,status,capacity,admitted_count FROM invitations WHERE id=? AND event_id=? FOR SHARE").use {
                it.setObject(1, invitationId)
                it.setObject(2, eventId)
                it.executeQuery().use { rows ->
                    if (!rows.next()) throw ApiException(404, ErrorCode.UNKNOWN_INVITATION, "Invitation introuvable.")
                    listOf(rows.getString(1), rows.getString(2), rows.getInt(3), rows.getInt(4))
                }
            }
        val entitlement =
            prepareStatement("SELECT status FROM access_entitlements WHERE event_id=? AND invitation_id=?").use {
                it.setObject(1, eventId)
                it.setObject(2, invitationId)
                it.executeQuery().use { rows ->
                    if (rows.next()) rows.getString(1) else null
                }
            }
        if (entitlement != "ACTIVE") return AccessDecision("DENY", invitationId.toString(), invitation[0] as String, invitation[1] as String, reason = "Le droit d’accès est absent ou révoqué.")
        validateContext(eventId, invitationId, sessionId, gateId)
        val rsvp =
            prepareStatement(
                "SELECT COALESCE(r.status, 'PENDING'), COALESCE(jsonb_array_length(r.confirmed_guest_ids), 0), COALESCE(s.rsvp_policy, 'OPTIONAL') " +
                    "FROM invitations i LEFT JOIN invitation_rsvp r ON r.invitation_id=i.id LEFT JOIN event_public_settings s ON s.event_id=i.event_id " +
                    "WHERE i.id=? AND i.event_id=?",
            ).use {
                it.setObject(1, invitationId)
                it.setObject(2, eventId)
                it.executeQuery().use { rows ->
                    if (rows.next()) {
                        Triple(rows.getString(1), rows.getInt(2), rows.getString(3))
                    } else {
                        null
                    }
                }
            }
        if (invitation[1] == "BLOCKED" ||
            invitation[1] == "CANCELLED"
        ) {
            return AccessDecision(
                "DENY",
                invitationId.toString(),
                invitation[0] as String,
                invitation[1] as String,
                rsvp?.first,
                invitation[2] as Int,
                invitation[3] as Int,
                (invitation[2] as Int) - (invitation[3] as Int),
                "Invitation bloquée ou annulée.",
            )
        }
        if (rsvp?.first ==
            "DECLINED"
        ) {
            return AccessDecision(
                "DENY",
                invitationId.toString(),
                invitation[0] as String,
                invitation[1] as String,
                rsvp.first,
                invitation[2] as Int,
                invitation[3] as Int,
                (invitation[2] as Int) - (invitation[3] as Int),
                "RSVP refusé.",
            )
        }
        val remaining = (invitation[2] as Int) - (invitation[3] as Int)
        if (remaining <= 0) return AccessDecision("DENY", invitationId.toString(), invitation[0] as String, invitation[1] as String, rsvp?.first, invitation[2] as Int, invitation[3] as Int, 0, "Capacité déjà consommée.")
        if (rsvp?.first == "PENDING" && rsvp.third == "REQUIRED") {
            return AccessDecision("REVIEW", invitationId.toString(), invitation[0] as String, invitation[1] as String, rsvp.first, invitation[2] as Int, invitation[3] as Int, remaining, "RSVP en attente de confirmation.")
        }
        if (rsvp?.first == "ACCEPTED" &&
            rsvp.second <= invitation[3] as Int
        ) {
            return AccessDecision("DENY", invitationId.toString(), invitation[0] as String, invitation[1] as String, rsvp.first, invitation[2] as Int, invitation[3] as Int, remaining, "Aucun bénéficiaire RSVP restant.")
        }
        return AccessDecision("ADMIT", invitationId.toString(), invitation[0] as String, invitation[1] as String, rsvp?.first, invitation[2] as Int, invitation[3] as Int, remaining)
    }

    private fun resolveInvitation(
        connection: Connection,
        eventId: UUID,
        qrContent: String,
    ): UUID {
        val token = parseCanonicalToken(qrContent)
        return connection
            .prepareStatement(
                "SELECT a.invitation_id FROM invitation_access_tokens a JOIN invitations i ON i.id=a.invitation_id WHERE a.token_hash=? AND a.revoked_at IS NULL AND i.event_id=? AND i.status NOT IN ('BLOCKED','CANCELLED') AND a.token_kind='UQR'",
            ).use {
                it.setString(1, InvitationAccessToken.hash(token))
                it.setObject(2, eventId)
                it.executeQuery().use { rows ->
                    if (rows.next()) rows.getObject(1, UUID::class.java) else throw ApiException(404, ErrorCode.UNKNOWN_INVITATION, "QR UQR inconnu, révoqué ou hors événement.")
                }
            }
    }

    private fun resolveTicket(
        connection: Connection,
        eventId: UUID,
        qrContent: String,
    ): UUID {
        val token = parseCanonicalToken(qrContent)
        return connection
            .prepareStatement(
                "SELECT t.id FROM ticket_access_tokens a " +
                    "JOIN event_tickets t ON t.id=a.ticket_id " +
                    "JOIN ticket_order_lines l ON l.id=t.order_line_id " +
                    "JOIN ticket_orders o ON o.id=l.order_id " +
                    "WHERE a.token_hash=? AND a.revoked_at IS NULL AND t.event_id=? " +
                    "AND t.status='ISSUED' AND o.status IN ('PAID','COMPLIMENTARY')",
            ).use {
                it.setString(1, InvitationAccessToken.hash(token))
                it.setObject(2, eventId)
                it.executeQuery().use { rows -> if (rows.next()) rows.getObject(1, UUID::class.java) else throw ApiException(404, ErrorCode.UNKNOWN_INVITATION, "QR ticket inconnu, révoqué ou hors événement.") }
            }
    }

    private fun Connection.evaluateTicket(
        eventId: UUID,
        ticketId: UUID,
        sessionId: String?,
        gateId: String?,
    ): AccessDecision {
        val ticket =
            prepareStatement("SELECT t.status,c.name FROM event_tickets t JOIN ticket_categories c ON c.id=t.category_id WHERE t.id=? AND t.event_id=?").use {
                it.setObject(1, ticketId)
                it.setObject(2, eventId)
                it.executeQuery().use { rows -> if (!rows.next()) throw ApiException(404, ErrorCode.UNKNOWN_INVITATION, "Billet introuvable.") else rows.getString(1) to rows.getString(2) }
            }
        if (ticket.first != "ISSUED") return AccessDecision("DENY", ticketId = ticketId.toString(), credentialType = "TICKET", displayName = ticket.second, invitationStatus = ticket.first, reason = "Billet utilisé, annulé ou révoqué.")
        validateTicketContext(this, eventId, sessionId, gateId)
        return AccessDecision("ADMIT", ticketId = ticketId.toString(), credentialType = "TICKET", displayName = ticket.second, invitationStatus = ticket.first, capacity = 1, admittedCount = 0, remainingCount = 1)
    }

    private fun validateTicketContext(
        connection: Connection,
        eventId: UUID,
        sessionId: String?,
        gateId: String?,
    ) {
        val session = sessionId?.let { runCatching { UUID.fromString(it) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "sessionId invalide.") } }
        val gate = gateId?.let { runCatching { UUID.fromString(it) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "gateId invalide.") } }
        if (session == null && gate == null) return
        if (session == null || gate == null) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "sessionId et gateId doivent être fournis ensemble.")
        val validGate =
            connection.prepareStatement("SELECT 1 FROM access_gates g JOIN access_zones z ON z.id=g.zone_id WHERE g.id=? AND z.event_id=? AND g.status='ACTIVE' AND z.status='ACTIVE'").use {
                it.setObject(1, gate)
                it.setObject(2, eventId)
                it.executeQuery().use { rows -> rows.next() }
            }
        if (!validGate) throw ApiException(403, ErrorCode.EVENT_ACCESS_DENIED, "Porte inactive ou étrangère à l’événement.")
        val validSession =
            connection.prepareStatement("SELECT 1 FROM event_sessions WHERE id=? AND event_id=? AND status='SCHEDULED' AND starts_at <= CURRENT_TIMESTAMP AND ends_at >= CURRENT_TIMESTAMP").use {
                it.setObject(1, session)
                it.setObject(2, eventId)
                it.executeQuery().use { rows -> rows.next() }
            }
        if (!validSession) throw ApiException(409, ErrorCode.EVENT_NOT_OPERATIONAL, "Session absente, annulée ou hors horaire.")
    }

    private fun parseCanonicalToken(content: String): String {
        val uri = runCatching { URI(content.trim()) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "QR invalide.") }
        val origin =
            runCatching { URI(guestWebOrigin.trimEnd('/')) }
                .getOrElse { throw ApiException(500, ErrorCode.INTERNAL_ERROR, "Origine Guest Web invalide.") }

        fun effectivePort(value: URI): Int =
            when {
                value.port >= 0 -> value.port
                value.scheme.equals("https", ignoreCase = true) -> 443
                else -> 80
            }

        if (uri.scheme != "https" || uri.host != origin.host || effectivePort(uri) != effectivePort(origin) || uri.query != null ||
            uri.fragment != null
        ) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Le QR doit être une URL HTTPS HappiGuest sans paramètres.")
        }
        val prefix = "/i/"
        if (!uri.path.startsWith(prefix) || uri.path.length <= prefix.length || uri.path.substring(prefix.length).contains('/')) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Chemin QR invalide.")
        val token = uri.path.removePrefix(prefix)
        if (!Regex("^[A-Za-z0-9_-]{32,}$").matches(token)) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Token QR invalide.")
        return token
    }

    private fun Connection.validateContext(
        eventId: UUID,
        invitationId: UUID,
        sessionId: String?,
        gateId: String?,
    ) {
        val session = sessionId?.let { value -> runCatching { UUID.fromString(value) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "sessionId invalide.") } }
        val gate = gateId?.let { value -> runCatching { UUID.fromString(value) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "gateId invalide.") } }
        if (session == null && gate == null) return
        if (session == null || gate == null) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "sessionId et gateId doivent être fournis ensemble.")
        val validGate =
            prepareStatement("SELECT z.event_id,g.id FROM access_gates g JOIN access_zones z ON z.id=g.zone_id WHERE g.id=? AND z.event_id=? AND g.status='ACTIVE' AND z.status='ACTIVE'").use {
                it.setObject(1, gate)
                it.setObject(2, eventId)
                it.executeQuery().use { rows ->
                    rows.next()
                }
            }
        if (!validGate) throw ApiException(403, ErrorCode.EVENT_ACCESS_DENIED, "Porte inactive ou étrangère à l’événement.")
        val validSession =
            prepareStatement("SELECT 1 FROM event_sessions WHERE id=? AND event_id=? AND status='SCHEDULED' AND starts_at <= CURRENT_TIMESTAMP AND ends_at >= CURRENT_TIMESTAMP").use {
                it.setObject(1, session)
                it.setObject(2, eventId)
                it.executeQuery().use { rows ->
                    rows.next()
                }
            }
        if (!validSession) throw ApiException(409, ErrorCode.EVENT_NOT_OPERATIONAL, "Session absente, annulée ou hors horaire.")
        val entitlement =
            prepareStatement("SELECT 1 FROM access_entitlements e JOIN access_entitlement_sessions es ON es.entitlement_id=e.id WHERE e.event_id=? AND e.invitation_id=? AND e.status='ACTIVE' AND es.session_id=?").use {
                it.setObject(1, eventId)
                it.setObject(2, invitationId)
                it.setObject(3, session)
                it.executeQuery().use { rows ->
                    rows.next()
                }
            }
        if (!entitlement) throw ApiException(403, ErrorCode.EVENT_ACCESS_DENIED, "Invitation non autorisée pour cette session.")
    }

    private fun Connection.requireZone(
        eventId: UUID,
        zoneId: UUID,
    ) {
        prepareStatement("SELECT 1 FROM access_zones WHERE id=? AND event_id=?").use {
            it.setObject(1, zoneId)
            it.setObject(2, eventId)
            it.executeQuery().use { rows ->
                if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Zone introuvable.")
            }
        }
    }

    private fun Connection.readZones(eventId: UUID): List<AccessZone> {
        val zones = mutableListOf<AccessZone>()
        prepareStatement("SELECT id,name,status FROM access_zones WHERE event_id=? ORDER BY name,id").use {
            it.setObject(1, eventId)
            it.executeQuery().use { rows ->
                while (rows.next()) {
                    zones +=
                        AccessZone(rows.getObject(1, UUID::class.java).toString(), eventId.toString(), rows.getString(2), rows.getString(3))
                }
            }
        }
        return zones.map { it.copy(gates = readGates(UUID.fromString(it.id))) }
    }

    private fun Connection.readGates(zoneId: UUID): List<AccessGate> =
        prepareStatement("SELECT id,name,status FROM access_gates WHERE zone_id=? ORDER BY name,id").use {
            it.setObject(1, zoneId)
            it.executeQuery().use { rows -> buildList { while (rows.next()) add(AccessGate(rows.getObject(1, UUID::class.java).toString(), zoneId.toString(), rows.getString(2), rows.getString(3))) } }
        }

    private fun Connection.readZone(
        eventId: UUID,
        zoneId: UUID,
    ): AccessZone? = readZones(eventId).firstOrNull { it.id == zoneId.toString() }

    private fun Connection.readGate(
        zoneId: UUID,
        gateId: UUID,
    ): AccessGate? = readGates(zoneId).firstOrNull { it.id == gateId.toString() }
}
