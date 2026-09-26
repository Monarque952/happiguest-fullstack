package com.happiguest.client

import kotlinx.serialization.Serializable

@Serializable data class User(val id: String, val username: String, val displayName: String, val role: String, val active: Boolean, val mustChangePassword: Boolean)
@Serializable data class AuthResponse(val accessToken: String, val refreshToken: String, val accessTokenExpiresAt: String, val user: User)
@Serializable data class Guest(val id: String, val name: String)
@Serializable data class Invitation(val id: String, val qrValue: String? = null, val displayName: String, val type: String, val capacity: Int, val admittedCount: Int, val remainingCount: Int, val tableId: String? = null, val tableName: String? = null, val phone: String? = null, val notes: String? = null, val status: String, val guests: List<Guest>)
@Serializable data class Table(val id: String, val name: String, val capacity: Int? = null, val notes: String? = null, val invitationCount: Int, val assignedGuestsCount: Int)
@Serializable data class CheckInResponse(val checkInId: String, val invitationId: String, val persons: Int, val admittedCount: Int, val remainingCount: Int, val invitationStatus: String, val createdAt: String)
@Serializable data class RefusalResponse(val refusalId: String, val createdAt: String)
@Serializable data class DashboardStatistics(val invitationsTotal: Int, val peopleExpected: Int, val peopleAdmitted: Int, val peopleRemaining: Int, val invitationsActive: Int, val invitationsPartiallyUsed: Int, val invitationsUsed: Int, val invitationsBlocked: Int, val invitationsCancelled: Int, val refusedAttempts: Int)
@Serializable data class LoginRequest(val username: String, val password: String, val deviceId: String? = null)
@Serializable data class RefreshRequest(val refreshToken: String)
@Serializable data class ResolveQrRequest(val qrValue: String)
@Serializable data class CheckInRequest(val invitationId: String, val persons: Int)
@Serializable data class RefusalRequest(val reason: String, val invitationId: String? = null)
@Serializable data class ApiErrorEnvelope(val error: ApiError)
@Serializable data class ApiError(val code: String, val message: String, val requestId: String, val details: Map<String, String> = emptyMap())
data class PageMetadata(val page: Int, val size: Int, val hasNext: Boolean)
data class Page<T>(val items: List<T>, val metadata: PageMetadata)
