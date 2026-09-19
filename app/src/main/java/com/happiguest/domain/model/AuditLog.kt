package com.happiguest.domain.model

data class AuditLog(
    val id: String,
    val timestamp: Long = System.currentTimeMillis(),
    val userId: String,
    val userName: String,
    val action: AuditAction,
    val invitationId: String? = null,
    val invitationName: String? = null,
    val description: String,
    val metadata: String = "",
    val requestId: String = ""
)
