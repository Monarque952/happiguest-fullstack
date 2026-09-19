package com.happiguest.backend.audit

import kotlinx.serialization.Serializable

@Serializable
data class AuditDto(
    val id: String,
    val actorUserId: String?,
    val actorDisplayName: String? = null,
    val action: String,
    val entityType: String?,
    val entityId: String?,
    val invitationName: String? = null,
    val description: String = "",
    val metadata: String,
    val requestId: String,
    val createdAt: String,
)
