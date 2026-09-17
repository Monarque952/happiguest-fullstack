package com.happiguest.domain.model

data class CheckIn(
    val id: String,
    val invitationId: String?,
    val invitationName: String,
    val countAdmitted: Int,
    val agentId: String,
    val agentName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: CheckInStatus = CheckInStatus.ACCEPTED,
    val refusalReason: String? = null,
    val tableName: String? = null,
    val notes: String? = null
)
