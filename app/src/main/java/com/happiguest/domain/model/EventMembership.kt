package com.happiguest.domain.model

data class EventMembership(
    val id: String,
    val eventId: String,
    val eventName: String,
    val organizationId: String,
    val role: String,
    val status: MembershipStatus,
    val eventStatus: EventStatus = EventStatus.ACTIVE,
    val operational: Boolean = true,
    val expiresAt: String? = null,
)

enum class EventStatus {
    DRAFT,
    ACTIVE,
    ARCHIVED,
}

enum class MembershipStatus {
    ACTIVE,
    EXPIRED,
    REVOKED,
}
