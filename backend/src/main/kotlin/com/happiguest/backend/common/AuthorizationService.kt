package com.happiguest.backend.common

import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.events.EventStatus
import com.happiguest.backend.memberships.EventMembership
import com.happiguest.backend.memberships.EventPermission
import com.happiguest.backend.memberships.JdbcMembershipService
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID

/**
 * Single server-side policy entry point for authenticated, event-scoped work.
 * It deliberately keeps role and lifecycle checks together so callers cannot
 * accidentally treat a membership role as a valid operational context.
 */
class AuthorizationService(
    private val database: DatabaseFactory,
) {
    fun requireGlobalRole(
        user: CurrentUser,
        vararg allowed: Role,
    ): CurrentUser {
        requirePasswordReady(user)
        if (user.role !in allowed) {
            throw ApiException(403, ErrorCode.GLOBAL_ROLE_DENIED, "Le rôle global ne permet pas cette action.")
        }
        return user
    }

    fun requireEventContext(
        user: CurrentUser,
        eventId: UUID,
    ): EventContext {
        requirePasswordReady(user)
        return database.transaction {
            val state =
                findEventState(this, user.id, eventId)
                    ?: throw ApiException(404, ErrorCode.EVENT_NOT_FOUND, "Événement introuvable.")
            // DRAFT events remain usable for organizer preparation and event-scoped
            // management. ARCHIVED is the terminal state rejected by this policy.
            if (state.eventStatus == EventStatus.ARCHIVED) {
                throw ApiException(403, ErrorCode.EVENT_NOT_OPERATIONAL, "Cet événement n'est pas opérationnel.")
            }
            val membership =
                state.membership
                    ?: throw ApiException(403, ErrorCode.EVENT_ACCESS_DENIED, "Aucun accès à cet événement.")
            if (membership.status != com.happiguest.backend.memberships.MembershipStatus.ACTIVE) {
                throw ApiException(403, membershipError(membership.status, membership.expiresAt), membershipMessage(membership.status))
            }
            if (membership.expiresAt?.let { runCatching { Instant.parse(it) }.getOrNull()?.isBefore(Instant.now()) } == true) {
                throw ApiException(403, ErrorCode.EVENT_MEMBERSHIP_EXPIRED, "L'accès à cet événement a expiré.")
            }
            EventContext(
                eventId = eventId,
                organizationId = UUID.fromString(membership.organizationId),
                membership = membership,
                eventStatus = state.eventStatus,
            )
        }
    }

    fun requireEventPermission(
        user: CurrentUser,
        eventId: UUID,
        permission: EventPermission,
    ): EventContext {
        val context = requireEventContext(user, eventId)
        if (user.role != Role.ADMIN) {
            JdbcMembershipService(database).requirePermission(context.membership, permission)
        }
        return context
    }

    private fun requirePasswordReady(user: CurrentUser) {
        if (user.mustChangePassword) {
            throw ApiException(403, ErrorCode.PASSWORD_CHANGE_REQUIRED, "Le changement de mot de passe est obligatoire avant toute autre action.")
        }
    }

    private fun membershipError(
        status: com.happiguest.backend.memberships.MembershipStatus,
        expiresAt: String?,
    ): ErrorCode =
        if (status == com.happiguest.backend.memberships.MembershipStatus.EXPIRED || expiresAt?.let { runCatching { Instant.parse(it) }.getOrNull()?.isBefore(Instant.now()) } == true) {
            ErrorCode.EVENT_MEMBERSHIP_EXPIRED
        } else {
            ErrorCode.EVENT_ACCESS_DENIED
        }

    private fun membershipMessage(status: com.happiguest.backend.memberships.MembershipStatus): String =
        when (status) {
            com.happiguest.backend.memberships.MembershipStatus.EXPIRED -> "L'accès à cet événement a expiré."
            com.happiguest.backend.memberships.MembershipStatus.REVOKED -> "L'accès à cet événement a été révoqué."
            com.happiguest.backend.memberships.MembershipStatus.ACTIVE -> "Aucun accès actif à cet événement."
        }

    private fun findEventState(
        connection: java.sql.Connection,
        userId: UUID,
        eventId: UUID,
    ): EventState? =
        connection
            .prepareStatement(
                """
                SELECT e.status AS event_status,
                       em.id, em.event_id, e.organization_id, em.user_id,
                       u.username, u.display_name, em.role, em.status AS membership_status,
                       em.expires_at
                FROM events e
                LEFT JOIN event_memberships em ON em.event_id = e.id AND em.user_id = ?
                LEFT JOIN users u ON u.id = em.user_id
                WHERE e.id = ?
                ORDER BY em.created_at DESC NULLS LAST
                LIMIT 1
                """.trimIndent(),
            ).use { statement ->
                statement.setObject(1, userId)
                statement.setObject(2, eventId)
                statement.executeQuery().use { rows ->
                    if (!rows.next()) null else rows.toEventState()
                }
            }

    private fun ResultSet.toEventState(): EventState {
        val membershipId = getString("id") ?: return EventState(EventStatus.valueOf(getString("event_status")), null)
        return EventState(
            eventStatus = EventStatus.valueOf(getString("event_status")),
            membership =
                EventMembership(
                    id = membershipId,
                    eventId = getObject("event_id", UUID::class.java).toString(),
                    organizationId = getObject("organization_id", UUID::class.java).toString(),
                    userId = getObject("user_id", UUID::class.java).toString(),
                    username = getString("username"),
                    displayName = getString("display_name"),
                    role = getString("role"),
                    status =
                        com.happiguest.backend.memberships.MembershipStatus
                            .valueOf(getString("membership_status")),
                    expiresAt = getTimestamp("expires_at")?.toInstant()?.toString(),
                ),
        )
    }

    private data class EventState(
        val eventStatus: EventStatus,
        val membership: EventMembership?,
    )
}
