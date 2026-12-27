package com.happiguest.backend.memberships

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.CurrentUser
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.sql.Connection
import java.util.UUID

class JdbcMembershipService(
    private val database: DatabaseFactory,
) : MembershipService {
    override fun requireActive(
        userId: UUID,
        eventId: UUID,
    ): EventMembership =
        database.transaction {
            findActive(userId, eventId)
                ?: throw ApiException(403, ErrorCode.FORBIDDEN, "Aucun accès actif à cet événement.")
        }

    override fun listForUser(userId: UUID): List<EventMembershipSummary> =
        database.transaction {
            val memberships = mutableListOf<EventMembershipSummary>()
            prepareStatement(
                """
                SELECT em.id, em.event_id, e.name AS event_name, e.organization_id,
                       e.status AS event_status, em.role, em.status, em.expires_at
                FROM event_memberships em
                JOIN events e ON e.id = em.event_id
                WHERE em.user_id = ?
                ORDER BY e.starts_at NULLS LAST, e.name
                """.trimIndent(),
            ).use { statement ->
                statement.setObject(1, userId)
                statement.executeQuery().use { rows ->
                    while (rows.next()) memberships += rows.toSummary()
                }
            }
            memberships
        }

    override fun listForEvent(
        eventId: UUID,
        actor: CurrentUser,
    ): List<EventMembership> =
        database.transaction {
            requireManager(this, eventId, actor)
            prepareStatement(
                """
                SELECT em.id, em.event_id, e.organization_id, em.user_id,
                       u.username, u.display_name, em.role, em.status, em.expires_at
                FROM event_memberships em
                JOIN events e ON e.id = em.event_id
                JOIN users u ON u.id = em.user_id
                WHERE em.event_id = ?
                ORDER BY em.created_at, em.id
                """.trimIndent(),
            ).use { statement ->
                statement.setObject(1, eventId)
                statement.executeQuery().use { rows ->
                    buildList {
                        while (rows.next()) add(rows.toMembership())
                    }
                }
            }
        }

    override fun create(
        eventId: UUID,
        userId: UUID,
        role: String,
        expiresAt: String?,
        actor: CurrentUser,
        requestId: String,
    ): EventMembership =
        database.transaction {
            // Platform administrators may explicitly provision an event membership.
            // Business reads and other mutations still require an active membership.
            if (actor.role.name != "ADMIN") requireManager(this, eventId, actor)
            prepareStatement("SELECT 1 FROM events WHERE id = ?").use {
                it.setObject(1, eventId)
                it.executeQuery().use { rows ->
                    if (!rows.next()) throw ApiException(404, ErrorCode.NOT_FOUND, "Événement introuvable. introuvable.")
                }
            }
            val normalizedRole = role.trim().uppercase()
            if (normalizedRole !in EVENT_ROLES) {
                throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Rôle événementiel invalide.")
            }
            val expiration = parseExpiration(expiresAt)
            if (!userExistsAndActive(this, userId)) {
                throw ApiException(404, ErrorCode.NOT_FOUND, "Utilisateur introuvable ou désactivé.")
            }
            val membershipId = UUID.randomUUID()
            try {
                prepareStatement(
                    "INSERT INTO event_memberships(id, event_id, user_id, role, status, expires_at) VALUES (?, ?, ?, ?, 'ACTIVE', ?)",
                ).use { statement ->
                    statement.setObject(1, membershipId)
                    statement.setObject(2, eventId)
                    statement.setObject(3, userId)
                    statement.setString(4, normalizedRole)
                    statement.setTimestamp(5, expiration)
                    statement.executeUpdate()
                }
            } catch (error: java.sql.SQLException) {
                if (error.sqlState == "23505") {
                    throw ApiException(409, ErrorCode.CONFLICT, "Cet utilisateur possède déjà une membership pour cet événement.")
                }
                throw error
            }
            writeAudit(actor.id, "MEMBERSHIP_CREATED", "MEMBERSHIP", membershipId, requestId = requestId, eventId = eventId)
            findMembership(this, eventId, membershipId)!!
        }

    override fun revoke(
        eventId: UUID,
        membershipId: UUID,
        actor: CurrentUser,
    ): EventMembership =
        database.transaction {
            requireManager(this, eventId, actor)
            val current =
                lockMembership(this, eventId, membershipId)
                    ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Membership introuvable.")
            if (current.userId == actor.id.toString()) {
                throw ApiException(409, ErrorCode.CONFLICT, "Un utilisateur ne peut pas révoquer sa propre membership.")
            }
            if (current.status == MembershipStatus.REVOKED) return@transaction current
            prepareStatement(
                "UPDATE event_memberships SET status = 'REVOKED', revoked_at = CURRENT_TIMESTAMP, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND event_id = ?",
            ).use { statement ->
                statement.setObject(1, membershipId)
                statement.setObject(2, eventId)
                statement.executeUpdate()
            }
            findMembership(this, eventId, membershipId)!!
        }

    override fun update(
        eventId: UUID,
        membershipId: UUID,
        body: UpdateEventMembershipRequest,
        actor: CurrentUser,
        requestId: String,
    ): EventMembership =
        database.transaction {
            requireManager(this, eventId, actor)
            val current = lockMembership(this, eventId, membershipId) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Membership introuvable.")
            if (current.userId == actor.id.toString()) throw ApiException(409, ErrorCode.CONFLICT, "Un utilisateur ne peut pas modifier sa propre membership.")
            if (!userExistsAndActive(this, UUID.fromString(current.userId))) throw ApiException(404, ErrorCode.NOT_FOUND, "Utilisateur introuvable ou désactivé.")
            val normalizedRole = body.role.trim().uppercase()
            if (normalizedRole !in EVENT_ROLES) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Rôle événementiel invalide.")
            val expiration = parseExpiration(body.expiresAt)
            if (expiration != null && expiration.toInstant().isBefore(java.time.Instant.now())) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "La date d'expiration doit être future.")
            prepareStatement("UPDATE event_memberships SET role = ?, expires_at = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND event_id = ?").use { statement ->
                statement.setString(1, normalizedRole)
                statement.setTimestamp(2, expiration)
                statement.setObject(3, membershipId)
                statement.setObject(4, eventId)
                statement.executeUpdate()
            }
            writeAudit(actor.id, "MEMBERSHIP_UPDATED", "MEMBERSHIP", membershipId, requestId = requestId, eventId = eventId)
            findMembership(this, eventId, membershipId)!!
        }

    override fun restore(
        eventId: UUID,
        membershipId: UUID,
        actor: CurrentUser,
        requestId: String,
    ): EventMembership =
        database.transaction {
            requireManager(this, eventId, actor)
            val current = lockMembership(this, eventId, membershipId) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Membership introuvable.")
            if (current.userId == actor.id.toString()) throw ApiException(409, ErrorCode.CONFLICT, "Un utilisateur ne peut pas restaurer sa propre membership.")
            if (!userExistsAndActive(this, UUID.fromString(current.userId))) throw ApiException(404, ErrorCode.NOT_FOUND, "Utilisateur introuvable ou désactivé.")
            if (current.status == MembershipStatus.ACTIVE) return@transaction current
            prepareStatement("UPDATE event_memberships SET status = 'ACTIVE', revoked_at = NULL, expires_at = NULL, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND event_id = ?").use { statement ->
                statement.setObject(1, membershipId)
                statement.setObject(2, eventId)
                statement.executeUpdate()
            }
            writeAudit(actor.id, "MEMBERSHIP_RESTORED", "MEMBERSHIP", membershipId, requestId = requestId, eventId = eventId)
            findMembership(this, eventId, membershipId)!!
        }

    override fun requirePermission(
        membership: EventMembership,
        permission: EventPermission,
    ) {
        val allowed =
            when (permission) {
                EventPermission.READ -> true
                EventPermission.CHECK_IN -> membership.role in CHECK_IN_ROLES
                EventPermission.MANAGE_EVENT -> membership.role in EVENT_MANAGER_ROLES
                EventPermission.MANAGE_MEMBERSHIPS -> membership.role in MEMBERSHIP_MANAGER_ROLES
                EventPermission.AUDIT -> membership.role in AUDIT_ROLES
            }
        if (!allowed) throw ApiException(403, ErrorCode.EVENT_PERMISSION_DENIED, "La permission événementielle est insuffisante.")
    }

    private fun Connection.findActive(
        userId: UUID,
        eventId: UUID,
    ): EventMembership? =
        prepareStatement(
            """
            SELECT em.id, em.event_id, e.organization_id, em.user_id,
                   u.username, u.display_name, em.role, em.status, em.expires_at
            FROM event_memberships em
            JOIN events e ON e.id = em.event_id
            JOIN users u ON u.id = em.user_id
            WHERE em.user_id = ?
              AND em.event_id = ?
              AND em.status = 'ACTIVE'
              AND e.status <> 'ARCHIVED'
              AND (em.expires_at IS NULL OR em.expires_at > CURRENT_TIMESTAMP)
            """.trimIndent(),
        ).use { statement ->
            statement.setObject(1, userId)
            statement.setObject(2, eventId)
            statement.executeQuery().use { rows ->
                if (!rows.next()) null else rows.toMembership()
            }
        }

    private fun requireManager(
        connection: Connection,
        eventId: UUID,
        actor: CurrentUser,
    ) {
        connection
            .prepareStatement(
                """
                SELECT 1 FROM event_memberships
                WHERE event_id = ? AND user_id = ?
                  AND role IN ('PLATFORM_ADMIN', 'ORG_ADMIN', 'EVENT_OWNER')
                  AND status = 'ACTIVE'
                  AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)
                """.trimIndent(),
            ).use { statement ->
                statement.setObject(1, eventId)
                statement.setObject(2, actor.id)
                statement.executeQuery().use { rows ->
                    if (!rows.next()) throw ApiException(403, ErrorCode.FORBIDDEN, "Gestion des memberships refusée.")
                }
            }
    }

    private fun userExistsAndActive(
        connection: Connection,
        userId: UUID,
    ): Boolean =
        connection.prepareStatement("SELECT active FROM users WHERE id = ?").use { statement ->
            statement.setObject(1, userId)
            statement.executeQuery().use { rows -> rows.next() && rows.getBoolean("active") }
        }

    private fun parseExpiration(value: String?): java.sql.Timestamp? {
        if (value.isNullOrBlank()) return null
        val instant =
            runCatching { java.time.Instant.parse(value) }
                .getOrElse { throw ApiException(400, ErrorCode.VALIDATION_ERROR, "expiresAt doit être une date ISO-8601 UTC valide.") }
        return java.sql.Timestamp.from(instant)
    }

    private fun findMembership(
        connection: Connection,
        eventId: UUID,
        membershipId: UUID,
    ): EventMembership? =
        connection
            .prepareStatement(
                """
                SELECT em.id, em.event_id, e.organization_id, em.user_id,
                       u.username, u.display_name, em.role, em.status, em.expires_at
                FROM event_memberships em
                JOIN events e ON e.id = em.event_id
                JOIN users u ON u.id = em.user_id
                WHERE em.event_id = ? AND em.id = ?
                """.trimIndent(),
            ).use { statement ->
                statement.setObject(1, eventId)
                statement.setObject(2, membershipId)
                statement.executeQuery().use { rows -> if (rows.next()) rows.toMembership() else null }
            }

    private fun lockMembership(
        connection: Connection,
        eventId: UUID,
        membershipId: UUID,
    ): EventMembership? =
        connection
            .prepareStatement(
                """
                SELECT em.id, em.event_id, e.organization_id, em.user_id,
                       u.username, u.display_name, em.role, em.status, em.expires_at
                FROM event_memberships em
                JOIN events e ON e.id = em.event_id
                JOIN users u ON u.id = em.user_id
                WHERE em.event_id = ? AND em.id = ?
                FOR UPDATE
                """.trimIndent(),
            ).use { statement ->
                statement.setObject(1, eventId)
                statement.setObject(2, membershipId)
                statement.executeQuery().use { rows -> if (rows.next()) rows.toMembership() else null }
            }

    private fun java.sql.ResultSet.toMembership(): EventMembership =
        EventMembership(
            id = getObject("id", UUID::class.java).toString(),
            eventId = getObject("event_id", UUID::class.java).toString(),
            organizationId = getObject("organization_id", UUID::class.java).toString(),
            userId = getObject("user_id", UUID::class.java).toString(),
            username = getString("username"),
            displayName = getString("display_name"),
            role = getString("role"),
            status = MembershipStatus.valueOf(getString("status")),
            expiresAt = getTimestamp("expires_at")?.toInstant()?.toString(),
        )

    private fun java.sql.ResultSet.toSummary(): EventMembershipSummary =
        EventMembershipSummary(
            id = getObject("id", UUID::class.java).toString(),
            eventId = getObject("event_id", UUID::class.java).toString(),
            eventName = getString("event_name"),
            organizationId = getObject("organization_id", UUID::class.java).toString(),
            role = getString("role"),
            status = MembershipStatus.valueOf(getString("status")),
            eventStatus =
                com.happiguest.backend.events.EventStatus
                    .valueOf(getString("event_status")),
            operational =
                getString("event_status") != "ARCHIVED" && getString("status") == "ACTIVE" &&
                    (getTimestamp("expires_at") == null || getTimestamp("expires_at").toInstant().isAfter(java.time.Instant.now())),
            expiresAt = getTimestamp("expires_at")?.toInstant()?.toString(),
        )

    private companion object {
        val EVENT_ROLES = setOf("ORG_ADMIN", "EVENT_OWNER", "EVENT_MANAGER", "SUPERVISOR", "CHECKIN_AGENT", "VENDOR", "GUEST")
        val CHECK_IN_ROLES = setOf("PLATFORM_ADMIN", "ORG_ADMIN", "EVENT_OWNER", "EVENT_MANAGER", "SUPERVISOR", "CHECKIN_AGENT")
        val EVENT_MANAGER_ROLES = setOf("PLATFORM_ADMIN", "ORG_ADMIN", "EVENT_OWNER", "EVENT_MANAGER")
        val MEMBERSHIP_MANAGER_ROLES = setOf("PLATFORM_ADMIN", "ORG_ADMIN", "EVENT_OWNER")
        val AUDIT_ROLES = setOf("PLATFORM_ADMIN", "ORG_ADMIN", "EVENT_OWNER", "EVENT_MANAGER", "SUPERVISOR")
    }
}
