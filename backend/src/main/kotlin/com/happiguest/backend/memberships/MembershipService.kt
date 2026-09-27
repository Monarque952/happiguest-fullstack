package com.happiguest.backend.memberships

import com.happiguest.backend.common.CurrentUser
import java.util.UUID

interface MembershipService {
    fun requireActive(
        userId: UUID,
        eventId: UUID,
    ): EventMembership

    fun listForUser(userId: UUID): List<EventMembershipSummary>

    fun listForEvent(
        eventId: UUID,
        actor: CurrentUser,
    ): List<EventMembership>

    fun listUserDirectory(
        eventId: UUID,
        actor: CurrentUser,
        query: String?,
        page: Int,
        size: Int,
    ): List<EventUserDirectoryEntry>

    fun create(
        eventId: UUID,
        userId: UUID,
        role: String,
        expiresAt: String?,
        actor: CurrentUser,
    ): EventMembership

    fun revoke(
        eventId: UUID,
        membershipId: UUID,
        actor: CurrentUser,
    ): EventMembership

    fun requirePermission(
        membership: EventMembership,
        permission: EventPermission,
    )
}

enum class EventPermission {
    READ,
    CHECK_IN,
    MANAGE_EVENT,
    MANAGE_MEMBERSHIPS,
    AUDIT,
}
