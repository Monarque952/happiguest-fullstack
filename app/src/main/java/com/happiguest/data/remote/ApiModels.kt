package com.happiguest.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class SessionTokens(
    val accessToken: String,
    val refreshToken: String,
    val accessTokenExpiresAt: String,
)

@Serializable
data class ApiUserDto(
    val id: String,
    val username: String,
    val displayName: String,
    val role: String,
    val active: Boolean = true,
    val mustChangePassword: Boolean = false,
)

@Serializable
data class EventMembershipDto(
    val id: String,
    val eventId: String,
    val eventName: String,
    val organizationId: String,
    val role: String,
    val status: String,
    val eventStatus: String = "ACTIVE",
    val operational: Boolean = true,
    val expiresAt: String? = null,
)

@Serializable
data class LoginRequestDto(val username: String, val password: String, val deviceId: String? = null)
@Serializable data class RefreshRequestDto(val refreshToken: String)
@Serializable data class LogoutRequestDto(val refreshToken: String)
@Serializable data class ChangePasswordRequestDto(val currentPassword: String, val newPassword: String)

@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val accessTokenExpiresAt: String,
    val user: ApiUserDto,
)

@Serializable data class ErrorEnvelopeDto(val error: ApiErrorDto)
@Serializable
data class ApiErrorDto(
    val code: String,
    val message: String,
    val requestId: String? = null,
    val details: Map<String, String> = emptyMap(),
)
@Serializable data class ResolveQrRequestDto(val qrValue: String)
@Serializable data class GuestDto(val id: String? = null, val name: String)

@Serializable
data class InvitationDto(
    val id: String,
    val qrValue: String? = null,
    val displayName: String,
    val type: String,
    val capacity: Int,
    val admittedCount: Int,
    val remainingCount: Int,
    val tableId: String? = null,
    val tableName: String? = null,
    val phone: String? = null,
    val notes: String? = null,
    val status: String,
    val guests: List<GuestDto> = emptyList(),
)

@Serializable
data class InvitationRequestDto(
    val qrValue: String? = null,
    val displayName: String,
    val type: String,
    val capacity: Int,
    val tableId: String? = null,
    val phone: String? = null,
    val notes: String? = null,
    val guests: List<GuestDto> = emptyList(),
)

@Serializable data class StatusReasonRequestDto(val reason: String? = null)

@Serializable
data class TableDto(
    val id: String,
    val name: String,
    val capacity: Int? = null,
    val notes: String? = null,
    val invitationCount: Int = 0,
    val assignedGuestsCount: Int = 0,
)

@Serializable data class TableRequestDto(val name: String, val capacity: Int? = null, val notes: String? = null)
@Serializable data class CheckInRequestDto(val invitationId: String, val persons: Int, val deviceId: String? = null, val sessionId: String? = null, val gateId: String? = null, val qrContent: String? = null, val clientRequestId: String? = null)
@Serializable
data class CheckInResponseDto(
    val checkInId: String,
    val invitationId: String,
    val persons: Int,
    val admittedCount: Int,
    val remainingCount: Int,
    val invitationStatus: String,
    val createdAt: String,
)
@Serializable data class AccessResolveRequestDto(val qrContent: String, val sessionId: String? = null, val gateId: String? = null)
@Serializable
data class AccessDecisionDto(
    val decision: String,
    val invitationId: String? = null,
    val displayName: String? = null,
    val invitationStatus: String? = null,
    val rsvpStatus: String? = null,
    val capacity: Int? = null,
    val admittedCount: Int? = null,
    val remainingCount: Int? = null,
    val reason: String? = null,
)
@Serializable
data class AccessCheckInRequestDto(
    val qrContent: String,
    val persons: Int,
    val sessionId: String? = null,
    val gateId: String? = null,
    val deviceId: String? = null,
    val clientRequestId: String? = null,
)
@Serializable data class ReverseRequestDto(val reason: String)
@Serializable
data class RefusalRequestDto(
    val invitationId: String? = null,
    val qrValue: String? = null,
    val reason: String,
    val deviceId: String? = null,
)
@Serializable data class RefusalResponseDto(val refusalId: String, val createdAt: String)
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

@Serializable
data class DashboardDto(
    val invitationsTotal: Int = 0,
    val peopleExpected: Int = 0,
    val peopleAdmitted: Int = 0,
    val peopleRemaining: Int = 0,
    val invitationsActive: Int = 0,
    val invitationsPartiallyUsed: Int = 0,
    val invitationsUsed: Int = 0,
    val invitationsBlocked: Int = 0,
    val invitationsCancelled: Int = 0,
    val refusedAttempts: Int = 0,
)
