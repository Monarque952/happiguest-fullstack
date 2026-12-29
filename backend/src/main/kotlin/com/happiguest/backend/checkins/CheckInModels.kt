package com.happiguest.backend.checkins

import kotlinx.serialization.Serializable

@Serializable
data class CheckInRequest(
    val invitationId: String,
    val persons: Int,
    val deviceId: String? = null,
    val clientRequestId: String? = null,
    val sessionId: String? = null,
    val gateId: String? = null,
    val qrContent: String? = null,
)

@Serializable
data class CheckInResponse(
    val checkInId: String,
    val invitationId: String,
    val persons: Int,
    val admittedCount: Int,
    val remainingCount: Int,
    val invitationStatus: String,
    val createdAt: String,
)

@Serializable
data class ReverseRequest(
    val reason: String,
)

@Serializable
data class RefusalRequest(
    val invitationId: String? = null,
    val qrValue: String? = null,
    val reason: String,
    val deviceId: String? = null,
    val clientRequestId: String? = null,
)

@Serializable
data class RefusalResponse(
    val refusalId: String,
    val createdAt: String,
)

@Serializable
data class RefusalHistoryDto(
    val id: String,
    val invitationId: String? = null,
    val eventId: String? = null,
    val qrFingerprint: String? = null,
    val reason: String,
    val agentUserId: String,
    val agentName: String? = null,
    val deviceId: String? = null,
    val createdAt: String,
)

@Serializable
data class CheckInHistoryDto(
    val id: String,
    val invitationId: String,
    val persons: Int,
    val agentUserId: String,
    val createdAt: String,
    val reversedAt: String? = null,
    val reverseReason: String? = null,
    val invitationName: String? = null,
    val agentName: String? = null,
    val tableName: String? = null,
)
