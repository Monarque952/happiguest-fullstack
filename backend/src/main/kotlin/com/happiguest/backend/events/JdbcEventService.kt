package com.happiguest.backend.events

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.CurrentUser
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.time.Instant
import java.util.UUID

class JdbcEventService(
    private val database: DatabaseFactory,
) : EventService {
    override fun create(
        organizationId: UUID,
        input: CreateEventRequest,
        actor: CurrentUser,
    ): EventDto =
        database.transaction {
            if (!canManageOrganization(actor, organizationId)) {
                throw ApiException(403, ErrorCode.FORBIDDEN, "Création d'événement non autorisée.")
            }
            ensureOrganizationActive(organizationId)
            if (runCatching { java.time.ZoneId.of(input.timeZone) }.isFailure || input.eventType !in setOf("WEDDING", "CORPORATE", "PRIVATE", "PUBLIC", "OTHER")) {
                throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Fuseau ou type invalide.")
            }
            if (input.name.trim().isBlank() || input.name.trim().length > 200) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Nom d'événement invalide.")
            val startsAt = EventTimeResolver.resolve(input.startsAt, input.startsLocal, input.timeZone, "startsAt")
            val endsAt = EventTimeResolver.resolve(input.endsAt, input.endsLocal, input.timeZone, "endsAt")
            if (startsAt != null && endsAt != null && endsAt.isBefore(startsAt)) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "La date de fin doit être postérieure à la date de début.")
            val eventId = UUID.randomUUID()
            try {
                prepareStatement(
                    "INSERT INTO events(id, organization_id, name, status, starts_at, ends_at, time_zone, event_type) VALUES (?, ?, ?, 'DRAFT', ?::timestamptz, ?::timestamptz, ?, ?)",
                ).use {
                    it.setObject(1, eventId)
                    it.setObject(2, organizationId)
                    it.setString(3, input.name.trim())
                    it.setString(4, startsAt?.toString())
                    it.setString(5, endsAt?.toString())
                    it.setString(6, input.timeZone)
                    it.setString(7, input.eventType)
                    it.executeUpdate()
                }
                prepareStatement(
                    "INSERT INTO event_memberships(id, event_id, user_id, role, status) VALUES (?, ?, ?, ?, 'ACTIVE')",
                ).use {
                    it.setObject(1, UUID.randomUUID())
                    it.setObject(2, eventId)
                    it.setObject(3, actor.id)
                    it.setString(4, if (actor.role.name == "ADMIN") "PLATFORM_ADMIN" else "EVENT_OWNER")
                    it.executeUpdate()
                }
            } catch (_: java.sql.SQLException) {
                throw ApiException(409, ErrorCode.CONFLICT, "Un événement portant ce nom existe déjà dans cette organisation.")
            }
            prepareStatement("INSERT INTO commerce_funnel(organization_id,stage) VALUES (?,'EVENT_CREATED')").use {
                it.setObject(1, organizationId)
                it.executeUpdate()
            }
            find(eventId)!!
        }

    override fun get(
        id: UUID,
        actor: CurrentUser,
    ): EventDto =
        database.transaction {
            val event = find(id) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Événement introuvable.")
            if (!canAccessEvent(actor, id)) throw ApiException(403, ErrorCode.FORBIDDEN, "Accès à cet événement refusé.")
            event
        }

    override fun update(
        id: UUID,
        input: UpdateEventRequest,
        actor: CurrentUser,
        requestId: String,
    ): EventDto =
        database.transaction {
            val current = lock(id) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Événement introuvable.")
            if (!canManageEvent(actor, id)) throw ApiException(403, ErrorCode.FORBIDDEN, "Modification de cet événement refusée.")
            if (current.status == EventStatus.ARCHIVED) throw ApiException(409, ErrorCode.CONFLICT, "Un événement archivé ne peut plus être modifié.")
            ensureEventOrganizationActive(id)
            if (input.name.trim().isBlank() || input.name.trim().length > 200) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Nom d'événement invalide.")
            val startsAt = parseInstant(input.startsAt, "startsAt")
            val endsAt = parseInstant(input.endsAt, "endsAt")
            if (startsAt != null && endsAt != null && endsAt.isBefore(startsAt)) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "La date de fin doit être postérieure à la date de début.")
            try {
                prepareStatement("UPDATE events SET name = ?, starts_at = ?::timestamptz, ends_at = ?::timestamptz, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use { statement ->
                    statement.setString(1, input.name.trim())
                    statement.setString(2, startsAt?.toString())
                    statement.setString(3, endsAt?.toString())
                    statement.setObject(4, id)
                    statement.executeUpdate()
                }
            } catch (_: java.sql.SQLException) {
                throw ApiException(409, ErrorCode.CONFLICT, "Un événement portant ce nom existe déjà dans cette organisation.")
            }
            writeAudit(actor.id, "EVENT_UPDATED", "EVENT", id, requestId = requestId, eventId = id)
            find(id)!!
        }

    override fun listForOrganization(
        organizationId: UUID,
        actor: CurrentUser,
    ): List<EventDto> =
        database.transaction {
            prepareStatement(
                """
                SELECT e.id, e.organization_id, e.name, e.status, e.starts_at, e.ends_at, e.time_zone, e.event_type
                FROM events e
                WHERE e.organization_id = ?
                  AND EXISTS (
                        SELECT 1 FROM event_memberships em
                        WHERE em.event_id = e.id
                          AND em.user_id = ?
                          AND em.status = 'ACTIVE'
                          AND (em.expires_at IS NULL OR em.expires_at > CURRENT_TIMESTAMP)
                    )
                ORDER BY e.starts_at NULLS LAST, e.name
                """.trimIndent(),
            ).use { statement ->
                statement.setObject(1, organizationId)
                statement.setObject(2, actor.id)
                statement.executeQuery().use { rows ->
                    buildList {
                        while (rows.next()) add(rows.toEvent())
                    }
                }
            }
        }

    fun archive(
        id: UUID,
        actor: CurrentUser,
        requestId: String = "internal",
    ): EventDto = changeArchiveState(id, actor, archived = true, requestId)

    fun restore(
        id: UUID,
        actor: CurrentUser,
        requestId: String = "internal",
    ): EventDto = changeArchiveState(id, actor, archived = false, requestId)

    fun publish(
        id: UUID,
        actor: CurrentUser,
        requestId: String,
    ): EventDto =
        database.transaction {
            val current = lock(id) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Événement introuvable.")
            if (!canManageEvent(actor, id)) throw ApiException(403, ErrorCode.FORBIDDEN, "Publication refusée.")
            ensureEventOrganizationActive(id)
            if (current.status == EventStatus.ACTIVE) return@transaction current
            if (current.status != EventStatus.DRAFT) throw ApiException(409, ErrorCode.CONFLICT, "Seul un brouillon peut être publié.")
            if (current.name.isBlank() || current.startsAt == null || current.endsAt == null ||
                !Instant.parse(current.endsAt).isAfter(Instant.parse(current.startsAt))
            ) {
                throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Un nom et des dates de début et de fin valides sont requis.")
            }
            prepareStatement("UPDATE events SET status = 'ACTIVE', updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setObject(1, id)
                it.executeUpdate()
            }
            writeAudit(actor.id, "EVENT_PUBLISHED", "EVENT", id, requestId = requestId, eventId = id)
            find(id)!!
        }

    private fun changeArchiveState(
        id: UUID,
        actor: CurrentUser,
        archived: Boolean,
        requestId: String,
    ): EventDto =
        database.transaction {
            val current = lock(id) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Événement introuvable.")
            if (!canManageEvent(actor, id)) throw ApiException(403, ErrorCode.FORBIDDEN, "Modification de cet événement refusée.")
            if (!archived) ensureEventOrganizationActive(id)
            if (archived && current.status == EventStatus.ARCHIVED) return@transaction current
            if (!archived && current.status != EventStatus.ARCHIVED) return@transaction current
            prepareStatement("UPDATE events SET status = ?, archived_at = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setString(1, if (archived) "ARCHIVED" else "DRAFT")
                it.setTimestamp(2, if (archived) java.sql.Timestamp.from(java.time.Instant.now()) else null)
                it.setObject(3, id)
                it.executeUpdate()
            }
            writeAudit(actor.id, if (archived) "EVENT_ARCHIVED" else "EVENT_RESTORED", "EVENT", id, requestId = requestId, eventId = id)
            find(id)!!
        }

    private fun java.sql.Connection.canManageOrganization(
        actor: CurrentUser,
        organizationId: UUID,
    ): Boolean =
        actor.role.name == "ADMIN" ||
            prepareStatement(
                "SELECT 1 FROM organization_owners WHERE user_id = ? AND organization_id = ?",
            ).use { statement ->
                statement.setObject(1, actor.id)
                statement.setObject(2, organizationId)
                statement.executeQuery().use { it.next() }
            } ||
            prepareStatement(
                """
                SELECT 1 FROM event_memberships em JOIN events e ON e.id = em.event_id
                WHERE em.user_id = ? AND e.organization_id = ?
                  AND em.role IN ('PLATFORM_ADMIN', 'ORG_ADMIN', 'EVENT_OWNER')
                  AND em.status = 'ACTIVE'
                  AND (em.expires_at IS NULL OR em.expires_at > CURRENT_TIMESTAMP)
                LIMIT 1
                """.trimIndent(),
            ).use { statement ->
                statement.setObject(1, actor.id)
                statement.setObject(2, organizationId)
                statement.executeQuery().use { it.next() }
            } ||
            prepareStatement(
                "SELECT 1 FROM organization_delegations WHERE organization_id = ? AND delegate_user_id = ? AND role = 'EVENT_MANAGER' AND status = 'ACTIVE' AND expires_at > CURRENT_TIMESTAMP",
            ).use { statement ->
                statement.setObject(1, organizationId)
                statement.setObject(2, actor.id)
                statement.executeQuery().use { it.next() }
            }

    private fun java.sql.Connection.canAccessEvent(
        actor: CurrentUser,
        eventId: UUID,
    ): Boolean =
        prepareStatement(
            "SELECT 1 FROM event_memberships WHERE event_id = ? AND user_id = ? AND status = 'ACTIVE' AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)",
        ).use { statement ->
            statement.setObject(1, eventId)
            statement.setObject(2, actor.id)
            statement.executeQuery().use { it.next() }
        }

    private fun java.sql.Connection.canManageEvent(
        actor: CurrentUser,
        eventId: UUID,
    ): Boolean =
        prepareStatement(
            """
            SELECT 1 FROM event_memberships WHERE event_id = ? AND user_id = ?
              AND role IN ('PLATFORM_ADMIN', 'ORG_ADMIN', 'EVENT_OWNER', 'EVENT_MANAGER')
              AND status = 'ACTIVE' AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)
            UNION ALL
            SELECT 1 FROM events e JOIN organization_delegations d ON d.organization_id = e.organization_id
            WHERE e.id = ? AND d.delegate_user_id = ? AND d.role = 'EVENT_MANAGER'
              AND d.status = 'ACTIVE' AND d.expires_at > CURRENT_TIMESTAMP
            LIMIT 1
            """.trimIndent(),
        ).use { statement ->
            statement.setObject(1, eventId)
            statement.setObject(2, actor.id)
            statement.setObject(3, eventId)
            statement.setObject(4, actor.id)
            statement.executeQuery().use { it.next() }
        }

    private fun java.sql.Connection.ensureEventOrganizationActive(eventId: UUID) {
        val organizationId =
            prepareStatement("SELECT organization_id FROM events WHERE id = ?").use { statement ->
                statement.setObject(1, eventId)
                statement.executeQuery().use { rows -> if (rows.next()) rows.getObject(1, UUID::class.java) else null }
            } ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Événement introuvable.")
        ensureOrganizationActive(organizationId)
    }

    private fun java.sql.Connection.ensureOrganizationActive(organizationId: UUID) {
        prepareStatement("SELECT status FROM organizations WHERE id = ?").use { statement ->
            statement.setObject(1, organizationId)
            statement.executeQuery().use { rows ->
                if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Organisation introuvable.")
                if (rows.getString(1) != "ACTIVE") throw ApiException(409, ErrorCode.CONFLICT, "Une organisation archivée ne peut pas être modifiée.")
            }
        }
    }

    private fun parseInstant(
        value: String?,
        field: String,
    ): Instant? =
        value?.takeIf { it.isNotBlank() }?.let {
            runCatching { Instant.parse(it) }.getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "$field doit être une date ISO-8601 UTC valide.") }
        }

    private fun java.sql.Connection.lock(id: UUID): EventDto? =
        prepareStatement("SELECT id, organization_id, name, status, starts_at, ends_at, time_zone, event_type FROM events WHERE id = ? FOR UPDATE").use { statement ->
            statement.setObject(1, id)
            statement.executeQuery().use { rows -> if (!rows.next()) null else rows.toEvent() }
        }

    private fun java.sql.Connection.find(id: UUID): EventDto? =
        prepareStatement("SELECT id, organization_id, name, status, starts_at, ends_at, time_zone, event_type FROM events WHERE id = ?").use { statement ->
            statement.setObject(1, id)
            statement.executeQuery().use { rows -> if (!rows.next()) null else rows.toEvent() }
        }

    private fun java.sql.ResultSet.toEvent(): EventDto =
        EventDto(
            id = getObject("id", UUID::class.java).toString(),
            organizationId = getObject("organization_id", UUID::class.java).toString(),
            name = getString("name"),
            status = EventStatus.valueOf(getString("status")),
            startsAt = getTimestamp("starts_at")?.toInstant()?.toString(),
            endsAt = getTimestamp("ends_at")?.toInstant()?.toString(),
            timeZone = getString("time_zone"),
            eventType = getString("event_type"),
        )
}
