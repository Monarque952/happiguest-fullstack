package com.happiguest.backend.operations

import kotlinx.serialization.Serializable

@Serializable
data class VenueDto(
    val id: String,
    val organizationId: String,
    val name: String,
    val addressLine: String? = null,
    val city: String? = null,
    val country: String = "CD",
    val notes: String? = null,
)

@Serializable
data class VenueRequest(
    val name: String,
    val addressLine: String? = null,
    val city: String? = null,
    val country: String = "CD",
    val notes: String? = null,
)

@Serializable
data class SessionDto(
    val id: String,
    val eventId: String,
    val organizationId: String,
    val venueId: String? = null,
    val name: String,
    val startsAt: String,
    val endsAt: String,
    val status: SessionStatus,
)

@Serializable
enum class SessionStatus {
    SCHEDULED,
    CANCELLED,
}

@Serializable
data class SessionRequest(
    val venueId: String? = null,
    val name: String,
    val startsAt: String,
    val endsAt: String,
)

@Serializable
data class DelegationDto(
    val id: String,
    val organizationId: String,
    val delegateUserId: String,
    val delegateUsername: String? = null,
    val role: String,
    val status: DelegationStatus,
    val expiresAt: String,
    val acceptedAt: String? = null,
)

@Serializable
enum class DelegationStatus {
    PENDING,
    ACTIVE,
    REVOKED,
}

@Serializable
data class CreateDelegationRequest(
    val delegateUserId: String,
    val role: String = "EVENT_MANAGER",
    val expiresAt: String,
)
