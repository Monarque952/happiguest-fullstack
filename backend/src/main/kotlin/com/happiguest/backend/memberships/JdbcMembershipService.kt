package com.happiguest.backend.memberships

import com.happiguest.backend.common.ApiException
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
                       em.role, em.status, em.expires_at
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
        if (!allowed) throw ApiException(403, ErrorCode.FORBIDDEN, "Permissions événementielles insuffisantes.")
    }

    private fun Connection.findActive(
        userId: UUID,
        eventId: UUID,
    ): EventMembership? =
        prepareStatement(
            """
            SELECT em.id, em.event_id, e.organization_id, em.user_id,
                   em.role, em.status, em.expires_at
            FROM event_memberships em
            JOIN events e ON e.id = em.event_id
            WHERE em.user_id = ?
              AND em.event_id = ?
              AND em.status = 'ACTIVE'
              AND (em.expires_at IS NULL OR em.expires_at > CURRENT_TIMESTAMP)
            """.trimIndent(),
        ).use { statement ->
            statement.setObject(1, userId)
            statement.setObject(2, eventId)
            statement.executeQuery().use { rows ->
                if (!rows.next()) null else rows.toMembership()
            }
        }

    private fun java.sql.ResultSet.toMembership(): EventMembership =
        EventMembership(
            id = getObject("id", UUID::class.java).toString(),
            eventId = getObject("event_id", UUID::class.java).toString(),
            organizationId = getObject("organization_id", UUID::class.java).toString(),
            userId = getObject("user_id", UUID::class.java).toString(),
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
            expiresAt = getTimestamp("expires_at")?.toInstant()?.toString(),
        )

    private companion object {
        val CHECK_IN_ROLES = setOf("PLATFORM_ADMIN", "ORG_ADMIN", "EVENT_OWNER", "EVENT_MANAGER", "SUPERVISOR", "CHECKIN_AGENT")
        val EVENT_MANAGER_ROLES = setOf("PLATFORM_ADMIN", "ORG_ADMIN", "EVENT_OWNER", "EVENT_MANAGER")
        val MEMBERSHIP_MANAGER_ROLES = setOf("PLATFORM_ADMIN", "ORG_ADMIN", "EVENT_OWNER")
        val AUDIT_ROLES = setOf("PLATFORM_ADMIN", "ORG_ADMIN", "EVENT_OWNER", "EVENT_MANAGER", "SUPERVISOR")
    }
}
