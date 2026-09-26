package com.happiguest.backend.memberships

import java.util.UUID

interface MembershipService {
    fun requireActive(
        userId: UUID,
        eventId: UUID,
    ): EventMembership

    fun listForUser(userId: UUID): List<EventMembershipSummary>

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
