package com.happiguest.backend.access

import kotlinx.serialization.Serializable

@Serializable
data class AccessZone(
    val id: String,
    val eventId: String,
    val name: String,
    val status: String,
    val gates: List<AccessGate> = emptyList(),
)

@Serializable
data class AccessGate(
    val id: String,
    val zoneId: String,
    val name: String,
    val status: String,
)

@Serializable
data class CreateAccessZoneRequest(
    val name: String,
)

@Serializable
data class CreateAccessGateRequest(
    val name: String,
)

@Serializable
data class UpdateAccessPolicyRequest(
    val name: String? = null,
    val status: String? = null,
)

@Serializable
data class AssignAccessSessionRequest(
    val sessionId: String,
)

@Serializable
data class AccessResolveRequest(
    val qrContent: String,
    val sessionId: String? = null,
    val gateId: String? = null,
)

@Serializable
data class AccessCheckInRequest(
    val qrContent: String,
    val persons: Int,
    val sessionId: String? = null,
    val gateId: String? = null,
    val deviceId: String? = null,
    val clientRequestId: String? = null,
)

@Serializable
data class AccessDecision(
    val decision: String,
    val invitationId: String? = null,
    val displayName: String? = null,
    val invitationStatus: String? = null,
    val rsvpStatus: String? = null,
    val capacity: Int? = null,
    val admittedCount: Int? = null,
    val remainingCount: Int? = null,
    val reason: String? = null,
    val ticketId: String? = null,
    val credentialType: String? = null,
)
