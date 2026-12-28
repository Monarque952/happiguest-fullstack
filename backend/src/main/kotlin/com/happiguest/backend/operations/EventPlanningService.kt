package com.happiguest.backend.operations

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.CurrentUser
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.sql.Connection
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

class EventPlanningService(
    private val database: DatabaseFactory,
) {
    fun listVenues(
        organizationId: UUID,
        actor: CurrentUser,
    ): List<VenueDto> =
        database.transaction {
            requireOrganizationReader(organizationId, actor)
            prepareStatement("SELECT id, organization_id, name, address_line, city, country, notes FROM event_venues WHERE organization_id=? ORDER BY name, id").use {
                it.setObject(1, organizationId)
                it.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.toVenue()) } }
            }
        }

    fun createVenue(
        organizationId: UUID,
        input: VenueRequest,
        actor: CurrentUser,
        requestId: String,
    ): VenueDto =
        database.transaction {
            requireOrganizationManager(organizationId, actor)
            validateVenue(input)
            val id = UUID.randomUUID()
            try {
                prepareStatement("INSERT INTO event_venues(id, organization_id, name, address_line, city, country, notes) VALUES (?,?,?,?,?,?,?)").use {
                    it.setObject(1, id)
                    it.setObject(2, organizationId)
                    it.setString(3, input.name.trim())
                    it.setString(4, input.addressLine?.trim())
                    it.setString(5, input.city?.trim())
                    it.setString(6, input.country.trim().uppercase())
                    it.setString(7, input.notes?.trim())
                    it.executeUpdate()
                }
            } catch (error: java.sql.SQLException) {
                if (error.sqlState == "23505") throw ApiException(409, ErrorCode.CONFLICT, "Ce lieu existe déjà dans cette organisation.")
                throw error
            }
            writeAudit(actor.id, "VENUE_CREATED", "VENUE", id, requestId = requestId)
            findVenue(this, organizationId, id)!!
        }

    fun updateVenue(
        organizationId: UUID,
        venueId: UUID,
        input: VenueRequest,
        actor: CurrentUser,
        requestId: String,
    ): VenueDto =
        database.transaction {
            requireOrganizationManager(organizationId, actor)
            validateVenue(input)
            try {
                prepareStatement("UPDATE event_venues SET name=?, address_line=?, city=?, country=?, notes=?, updated_at=CURRENT_TIMESTAMP WHERE id=? AND organization_id=?").use {
                    it.setString(1, input.name.trim())
                    it.setString(2, input.addressLine?.trim())
                    it.setString(3, input.city?.trim())
                    it.setString(4, input.country.trim().uppercase())
                    it.setString(5, input.notes?.trim())
                    it.setObject(6, venueId)
                    it.setObject(7, organizationId)
                    if (it.executeUpdate() == 0) throw ApiException(404, ErrorCode.NOT_FOUND, "Lieu introuvable.")
                }
            } catch (error: java.sql.SQLException) {
                if (error.sqlState == "23505") throw ApiException(409, ErrorCode.CONFLICT, "Ce lieu existe déjà dans cette organisation.")
                throw error
            }
            writeAudit(actor.id, "VENUE_UPDATED", "VENUE", venueId, requestId = requestId)
            findVenue(this, organizationId, venueId)!!
        }

    fun deleteVenue(
        organizationId: UUID,
        venueId: UUID,
        actor: CurrentUser,
        requestId: String,
    ) = database.transaction {
        requireOrganizationManager(organizationId, actor)
        try {
            prepareStatement("DELETE FROM event_venues WHERE id=? AND organization_id=?").use {
                it.setObject(1, venueId)
                it.setObject(2, organizationId)
                if (it.executeUpdate() == 0) throw ApiException(404, ErrorCode.NOT_FOUND, "Lieu introuvable.")
            }
        } catch (error: java.sql.SQLException) {
            if (error.sqlState == "23503") throw ApiException(409, ErrorCode.CONFLICT, "Ce lieu est utilisé par une session.")
            throw error
        }
        writeAudit(actor.id, "VENUE_DELETED", "VENUE", venueId, requestId = requestId)
    }

    fun listSessions(
        eventId: UUID,
        actor: CurrentUser,
    ): List<SessionDto> =
        database.transaction {
            val organizationId = requireEventReader(eventId, actor)
            prepareStatement("SELECT id, event_id, organization_id, venue_id, name, starts_at, ends_at, status FROM event_sessions WHERE event_id=? AND organization_id=? ORDER BY starts_at, id").use {
                it.setObject(1, eventId)
                it.setObject(2, organizationId)
                it.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.toSession()) } }
            }
        }

    fun createSession(
        eventId: UUID,
        input: SessionRequest,
        actor: CurrentUser,
        requestId: String,
    ): SessionDto =
        database.transaction {
            val organizationId = requireEventManager(eventId, actor)
            val times = validateSession(input)
            validateVenueBelongs(this, organizationId, input.venueId)
            val id = UUID.randomUUID()
            try {
                prepareStatement("INSERT INTO event_sessions(id, organization_id, event_id, venue_id, name, starts_at, ends_at) VALUES (?,?,?,?,?,?,?)").use {
                    it.setObject(1, id)
                    it.setObject(2, organizationId)
                    it.setObject(3, eventId)
                    it.setObject(4, input.venueId?.let(UUID::fromString))
                    it.setString(5, input.name.trim())
                    it.setTimestamp(6, java.sql.Timestamp.from(times.first))
                    it.setTimestamp(7, java.sql.Timestamp.from(times.second))
                    it.executeUpdate()
                }
            } catch (error: java.sql.SQLException) {
                if (error.sqlState == "23505") throw ApiException(409, ErrorCode.CONFLICT, "Une session portant ce nom existe déjà pour cet événement.")
                throw error
            }
            writeAudit(actor.id, "SESSION_CREATED", "SESSION", id, requestId = requestId, eventId = eventId)
            findSession(this, eventId, id)!!
        }

    fun updateSession(
        eventId: UUID,
        sessionId: UUID,
        input: SessionRequest,
        actor: CurrentUser,
        requestId: String,
    ): SessionDto =
        database.transaction {
            requireEventManager(eventId, actor)
            val times = validateSession(input)
            val organizationId = eventOrganization(this, eventId)
            validateVenueBelongs(this, organizationId, input.venueId)
            try {
                prepareStatement("UPDATE event_sessions SET venue_id=?, name=?, starts_at=?, ends_at=?, updated_at=CURRENT_TIMESTAMP WHERE id=? AND event_id=? AND organization_id=?").use {
                    it.setObject(1, input.venueId?.let(UUID::fromString))
                    it.setString(2, input.name.trim())
                    it.setTimestamp(3, java.sql.Timestamp.from(times.first))
                    it.setTimestamp(4, java.sql.Timestamp.from(times.second))
                    it.setObject(5, sessionId)
                    it.setObject(6, eventId)
                    it.setObject(7, organizationId)
                    if (it.executeUpdate() == 0) throw ApiException(404, ErrorCode.NOT_FOUND, "Session introuvable.")
                }
            } catch (error: java.sql.SQLException) {
                if (error.sqlState == "23505") throw ApiException(409, ErrorCode.CONFLICT, "Une session portant ce nom existe déjà pour cet événement.")
                throw error
            }
            writeAudit(actor.id, "SESSION_UPDATED", "SESSION", sessionId, requestId = requestId, eventId = eventId)
            findSession(this, eventId, sessionId)!!
        }

    fun changeSessionStatus(
        eventId: UUID,
        sessionId: UUID,
        cancelled: Boolean,
        actor: CurrentUser,
        requestId: String,
    ): SessionDto =
        database.transaction {
            requireEventManager(eventId, actor)
            val status = if (cancelled) SessionStatus.CANCELLED else SessionStatus.SCHEDULED
            prepareStatement("UPDATE event_sessions SET status=?, updated_at=CURRENT_TIMESTAMP WHERE id=? AND event_id=?").use {
                it.setString(1, status.name)
                it.setObject(2, sessionId)
                it.setObject(3, eventId)
                if (it.executeUpdate() == 0) throw ApiException(404, ErrorCode.NOT_FOUND, "Session introuvable.")
            }
            writeAudit(actor.id, if (cancelled) "SESSION_CANCELLED" else "SESSION_RESTORED", "SESSION", sessionId, requestId = requestId, eventId = eventId)
            findSession(this, eventId, sessionId)!!
        }

    fun listDelegations(
        organizationId: UUID,
        actor: CurrentUser,
    ): List<DelegationDto> =
        database.transaction {
            requireOrganizationOwner(organizationId, actor)
            prepareStatement(
                "SELECT d.id, d.organization_id, d.delegate_user_id, u.username, d.role, d.status, d.expires_at, d.accepted_at FROM organization_delegations d JOIN users u ON u.id=d.delegate_user_id WHERE d.organization_id=? ORDER BY d.created_at DESC, d.id",
            ).use {
                it.setObject(1, organizationId)
                it.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.toDelegation()) } }
            }
        }

    fun createDelegation(
        organizationId: UUID,
        input: CreateDelegationRequest,
        actor: CurrentUser,
        requestId: String,
    ): DelegationDto =
        database.transaction {
            requireOrganizationOwner(organizationId, actor)
            if (input.role.trim().uppercase() != "EVENT_MANAGER") throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Rôle de délégation invalide.")
            val delegate = runCatching { UUID.fromString(input.delegateUserId) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Utilisateur invalide.") }
            val expires = parseExpiry(input.expiresAt)
            if (delegate == actor.id) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Un utilisateur ne peut pas se déléguer son propre accès.")
            val id = UUID.randomUUID()
            try {
                prepareStatement("INSERT INTO organization_delegations(id, organization_id, delegate_user_id, granted_by, role, expires_at) SELECT ?,?,?,?,?,? WHERE EXISTS (SELECT 1 FROM users WHERE id=? AND active=TRUE)").use {
                    it.setObject(1, id)
                    it.setObject(2, organizationId)
                    it.setObject(3, delegate)
                    it.setObject(4, actor.id)
                    it.setString(5, "EVENT_MANAGER")
                    it.setTimestamp(6, java.sql.Timestamp.from(expires))
                    it.setObject(7, delegate)
                    if (it.executeUpdate() == 0) throw ApiException(404, ErrorCode.NOT_FOUND, "Utilisateur introuvable ou désactivé.")
                }
            } catch (error: java.sql.SQLException) {
                if (error.sqlState == "23505") throw ApiException(409, ErrorCode.CONFLICT, "Une délégation active existe déjà pour cet utilisateur.")
                throw error
            }
            writeAudit(actor.id, "DELEGATION_CREATED", "ORGANIZATION_DELEGATION", id, requestId = requestId)
            findDelegation(this, organizationId, id)!!
        }

    fun acceptDelegation(
        delegationId: UUID,
        actor: CurrentUser,
        requestId: String,
    ): DelegationDto =
        database.transaction {
            prepareStatement("UPDATE organization_delegations SET status='ACTIVE', accepted_at=CURRENT_TIMESTAMP, updated_at=CURRENT_TIMESTAMP WHERE id=? AND delegate_user_id=? AND status='PENDING' AND expires_at>CURRENT_TIMESTAMP").use {
                it.setObject(1, delegationId)
                it.setObject(2, actor.id)
                if (it.executeUpdate() == 0) throw ApiException(404, ErrorCode.NOT_FOUND, "Délégation introuvable, expirée ou déjà traitée.")
            }
            writeAudit(actor.id, "DELEGATION_ACCEPTED", "ORGANIZATION_DELEGATION", delegationId, requestId = requestId)
            findDelegationById(this, delegationId)!!
        }

    fun revokeDelegation(
        delegationId: UUID,
        actor: CurrentUser,
        requestId: String,
    ): DelegationDto =
        database.transaction {
            val delegation = findDelegationById(this, delegationId) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Délégation introuvable.")
            val ownerCanRevoke =
                prepareStatement("SELECT 1 FROM organization_owners WHERE organization_id=? AND user_id=?").use {
                    it.setObject(1, UUID.fromString(delegation.organizationId))
                    it.setObject(2, actor.id)
                    it.executeQuery().use { rows -> rows.next() }
                }
            if (actor.role.name != "ADMIN" && actor.id.toString() != delegation.delegateUserId && !ownerCanRevoke) throw ApiException(403, ErrorCode.FORBIDDEN, "Révocation non autorisée.")
            prepareStatement("UPDATE organization_delegations SET status='REVOKED', revoked_at=CURRENT_TIMESTAMP, updated_at=CURRENT_TIMESTAMP WHERE id=? AND status<> 'REVOKED'").use {
                it.setObject(1, delegationId)
                it.executeUpdate()
            }
            writeAudit(actor.id, "DELEGATION_REVOKED", "ORGANIZATION_DELEGATION", delegationId, requestId = requestId)
            findDelegationById(this, delegationId)!!
        }

    private fun Connection.requireOrganizationManager(
        organizationId: UUID,
        actor: CurrentUser,
    ) {
        val allowed =
            actor.role.name == "ADMIN" ||
                prepareStatement("SELECT 1 FROM organization_owners WHERE organization_id=? AND user_id=?").use {
                    it.setObject(1, organizationId)
                    it.setObject(2, actor.id)
                    it.executeQuery().use { rows -> rows.next() }
                } ||
                prepareStatement("SELECT 1 FROM organization_delegations WHERE organization_id=? AND delegate_user_id=? AND role='EVENT_MANAGER' AND status='ACTIVE' AND expires_at>CURRENT_TIMESTAMP").use {
                    it.setObject(1, organizationId)
                    it.setObject(2, actor.id)
                    it.executeQuery().use { rows -> rows.next() }
                }
        if (!allowed) throw ApiException(403, ErrorCode.FORBIDDEN, "Gestion de cette organisation refusée.")
    }

    private fun Connection.requireOrganizationOwner(
        organizationId: UUID,
        actor: CurrentUser,
    ) {
        val allowed =
            actor.role.name == "ADMIN" ||
                prepareStatement("SELECT 1 FROM organization_owners WHERE organization_id=? AND user_id=?").use {
                    it.setObject(1, organizationId)
                    it.setObject(2, actor.id)
                    it.executeQuery().use { rows -> rows.next() }
                }
        if (!allowed) throw ApiException(403, ErrorCode.FORBIDDEN, "Seul le propriétaire peut gérer les délégations.")
    }

    private fun Connection.requireOrganizationReader(
        organizationId: UUID,
        actor: CurrentUser,
    ) {
        val allowed =
            actor.role.name == "ADMIN" ||
                prepareStatement("SELECT 1 FROM organization_owners WHERE organization_id=? AND user_id=?").use {
                    it.setObject(1, organizationId)
                    it.setObject(2, actor.id)
                    it.executeQuery().use { rows -> rows.next() }
                } ||
                prepareStatement("SELECT 1 FROM event_memberships em JOIN events e ON e.id=em.event_id WHERE e.organization_id=? AND em.user_id=? AND em.status='ACTIVE' AND (em.expires_at IS NULL OR em.expires_at>CURRENT_TIMESTAMP)").use {
                    it.setObject(1, organizationId)
                    it.setObject(2, actor.id)
                    it.executeQuery().use { rows -> rows.next() }
                } ||
                prepareStatement("SELECT 1 FROM organization_delegations WHERE organization_id=? AND delegate_user_id=? AND status='ACTIVE' AND expires_at>CURRENT_TIMESTAMP").use {
                    it.setObject(1, organizationId)
                    it.setObject(2, actor.id)
                    it.executeQuery().use { rows -> rows.next() }
                }
        if (!allowed) throw ApiException(403, ErrorCode.FORBIDDEN, "Accès à cette organisation refusé.")
    }

    private fun Connection.requireEventReader(
        eventId: UUID,
        actor: CurrentUser,
    ): UUID {
        val org = eventOrganization(this, eventId)
        requireOrganizationReader(org, actor)
        return org
    }

    private fun Connection.requireEventManager(
        eventId: UUID,
        actor: CurrentUser,
    ): UUID {
        val org = eventOrganization(this, eventId)
        val allowed =
            actor.role.name == "ADMIN" ||
                prepareStatement("SELECT 1 FROM event_memberships WHERE event_id=? AND user_id=? AND role IN ('ORG_ADMIN','EVENT_OWNER','EVENT_MANAGER') AND status='ACTIVE' AND (expires_at IS NULL OR expires_at>CURRENT_TIMESTAMP)").use {
                    it.setObject(1, eventId)
                    it.setObject(2, actor.id)
                    it.executeQuery().use { rows -> rows.next() }
                } ||
                prepareStatement("SELECT 1 FROM organization_owners WHERE organization_id=? AND user_id=?").use {
                    it.setObject(1, org)
                    it.setObject(2, actor.id)
                    it.executeQuery().use { rows -> rows.next() }
                } ||
                prepareStatement("SELECT 1 FROM organization_delegations WHERE organization_id=? AND delegate_user_id=? AND role='EVENT_MANAGER' AND status='ACTIVE' AND expires_at>CURRENT_TIMESTAMP").use {
                    it.setObject(1, org)
                    it.setObject(2, actor.id)
                    it.executeQuery().use { rows -> rows.next() }
                }
        if (!allowed) throw ApiException(403, ErrorCode.FORBIDDEN, "Gestion de cet événement refusée.")
        return org
    }

    private fun eventOrganization(
        connection: Connection,
        eventId: UUID,
    ): UUID =
        connection.prepareStatement("SELECT organization_id FROM events WHERE id=?").use {
            it.setObject(1, eventId)
            it.executeQuery().use { rows -> if (rows.next()) rows.getObject(1, UUID::class.java) else throw ApiException(404, ErrorCode.NOT_FOUND, "Événement introuvable.") }
        }

    private fun validateVenueBelongs(
        connection: Connection,
        organizationId: UUID,
        venueId: String?,
    ) {
        if (venueId == null) return
        val parsed = runCatching { UUID.fromString(venueId) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Lieu invalide.") }
        connection.prepareStatement("SELECT 1 FROM event_venues WHERE id=? AND organization_id=?").use {
            it.setObject(1, parsed)
            it.setObject(2, organizationId)
            it.executeQuery().use { rows -> if (!rows.next()) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Le lieu n'appartient pas à cette organisation.") }
        }
    }

    private fun validateVenue(input: VenueRequest) {
        if (input.name.trim().isBlank() || input.name.trim().length > 200 || input.addressLine.orEmpty().length > 300 || input.city.orEmpty().length > 120 || input.notes.orEmpty().length > 1000 ||
            !input.country.trim().matches(Regex("[A-Za-z]{2}"))
        ) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Informations de lieu invalides.")
        }
    }

    private fun validateSession(input: SessionRequest): Pair<Instant, Instant> {
        if (input.name.trim().isBlank() || input.name.trim().length > 200) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Nom de session invalide.")
        val starts = runCatching { Instant.parse(input.startsAt) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Date de début invalide.") }
        val ends = runCatching { Instant.parse(input.endsAt) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Date de fin invalide.") }
        if (!ends.isAfter(starts)) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "La fin doit être postérieure au début.")
        return starts to ends
    }

    private fun parseExpiry(value: String): Instant {
        val expires = runCatching { Instant.parse(value) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Expiration invalide.") }
        if (!expires.isAfter(Instant.now()) || expires.isAfter(Instant.now().plus(365, ChronoUnit.DAYS))) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "L'expiration doit être future et inférieure à un an.")
        return expires
    }

    private fun findVenue(
        connection: Connection,
        organizationId: UUID,
        venueId: UUID,
    ): VenueDto? =
        connection.prepareStatement("SELECT id, organization_id, name, address_line, city, country, notes FROM event_venues WHERE organization_id=? AND id=?").use {
            it.setObject(1, organizationId)
            it.setObject(2, venueId)
            it.executeQuery().use { rows -> if (rows.next()) rows.toVenue() else null }
        }

    private fun findSession(
        connection: Connection,
        eventId: UUID,
        sessionId: UUID,
    ): SessionDto? =
        connection.prepareStatement("SELECT id, event_id, organization_id, venue_id, name, starts_at, ends_at, status FROM event_sessions WHERE event_id=? AND id=?").use {
            it.setObject(1, eventId)
            it.setObject(2, sessionId)
            it.executeQuery().use { rows -> if (rows.next()) rows.toSession() else null }
        }

    private fun findDelegation(
        connection: Connection,
        organizationId: UUID,
        delegationId: UUID,
    ): DelegationDto? =
        connection
            .prepareStatement(
                "SELECT d.id, d.organization_id, d.delegate_user_id, u.username, d.role, d.status, d.expires_at, d.accepted_at FROM organization_delegations d JOIN users u ON u.id=d.delegate_user_id WHERE d.organization_id=? AND d.id=?",
            ).use {
                it.setObject(1, organizationId)
                it.setObject(2, delegationId)
                it.executeQuery().use { rows -> if (rows.next()) rows.toDelegation() else null }
            }

    private fun findDelegationById(
        connection: Connection,
        delegationId: UUID,
    ): DelegationDto? =
        connection.prepareStatement("SELECT d.id, d.organization_id, d.delegate_user_id, u.username, d.role, d.status, d.expires_at, d.accepted_at FROM organization_delegations d JOIN users u ON u.id=d.delegate_user_id WHERE d.id=?").use {
            it.setObject(1, delegationId)
            it.executeQuery().use { rows -> if (rows.next()) rows.toDelegation() else null }
        }

    private fun java.sql.ResultSet.toVenue() =
        VenueDto(getObject("id", UUID::class.java).toString(), getObject("organization_id", UUID::class.java).toString(), getString("name"), getString("address_line"), getString("city"), getString("country"), getString("notes"))

    private fun java.sql.ResultSet.toSession() =
        SessionDto(
            getObject("id", UUID::class.java).toString(),
            getObject("event_id", UUID::class.java).toString(),
            getObject("organization_id", UUID::class.java).toString(),
            getObject("venue_id", UUID::class.java)?.toString(),
            getString("name"),
            getTimestamp("starts_at").toInstant().toString(),
            getTimestamp("ends_at").toInstant().toString(),
            SessionStatus.valueOf(getString("status")),
        )

    private fun java.sql.ResultSet.toDelegation() =
        DelegationDto(
            getObject("id", UUID::class.java).toString(),
            getObject("organization_id", UUID::class.java).toString(),
            getObject("delegate_user_id", UUID::class.java).toString(),
            getString("username"),
            getString("role"),
            DelegationStatus.valueOf(getString("status")),
            getTimestamp("expires_at").toInstant().toString(),
            getTimestamp("accepted_at")?.toInstant()?.toString(),
        )
}
