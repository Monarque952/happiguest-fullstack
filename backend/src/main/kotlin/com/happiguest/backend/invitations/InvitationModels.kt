package com.happiguest.backend.invitations

import kotlinx.serialization.Serializable

@Serializable
data class GuestInput(
    val id: String? = null,
    val name: String,
)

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
    val guests: List<GuestInput>,
)

@Serializable
data class CreateInvitationRequest(
    val qrValue: String,
    val displayName: String,
    val type: String,
    val capacity: Int,
    val tableId: String? = null,
    val phone: String? = null,
    val notes: String? = null,
    val guests: List<GuestInput> = emptyList(),
)

@Serializable
data class UpdateInvitationRequest(
    val displayName: String,
    val type: String,
    val capacity: Int,
    val tableId: String? = null,
    val phone: String? = null,
    val notes: String? = null,
    val guests: List<GuestInput> = emptyList(),
)

@Serializable
data class ResolveQrRequest(
    val qrValue: String,
)

@Serializable
data class StatusReasonRequest(
    val reason: String? = null,
)
