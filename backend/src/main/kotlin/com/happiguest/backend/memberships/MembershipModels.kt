package com.happiguest.backend.memberships

import kotlinx.serialization.Serializable

@Serializable
enum class MembershipStatus {
    ACTIVE,
    EXPIRED,
    REVOKED,
}

@Serializable
data class EventMembershipSummary(
    val id: String,
    val eventId: String,
    val eventName: String,
    val organizationId: String,
    val role: String,
    val status: MembershipStatus,
    val eventStatus: com.happiguest.backend.events.EventStatus = com.happiguest.backend.events.EventStatus.ACTIVE,
    val operational: Boolean = true,
    val expiresAt: String? = null,
)

@Serializable
data class EventMembership(
    val id: String,
    val eventId: String,
    val organizationId: String,
    val userId: String,
    val username: String? = null,
    val displayName: String? = null,
    val role: String,
    val status: MembershipStatus,
    val expiresAt: String? = null,
)

@Serializable
data class CreateEventMembershipRequest(
    val userId: String,
    val role: String,
    val expiresAt: String? = null,
)

@Serializable
data class UpdateEventMembershipRequest(
    val role: String,
    val expiresAt: String? = null,
)
