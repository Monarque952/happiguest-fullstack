package com.happiguest.domain.model

data class EventMembership(
    val id: String,
    val eventId: String,
    val eventName: String,
    val organizationId: String,
    val role: String,
    val status: MembershipStatus,
    val expiresAt: String? = null,
)

enum class MembershipStatus {
    ACTIVE,
    EXPIRED,
    REVOKED,
}
