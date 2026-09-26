package com.happiguest.backend.memberships

import java.util.UUID

interface MembershipService {
    fun requireActive(
        userId: UUID,
        eventId: UUID,
    ): EventMembershipSummary

    fun listForUser(userId: UUID): List<EventMembershipSummary>
}
