package com.happiguest.backend.tables

import kotlinx.serialization.Serializable

@Serializable
data class TableDto(
    val id: String,
    val name: String,
    val capacity: Int?,
    val notes: String?,
    val invitationCount: Int = 0,
    val assignedGuestsCount: Int = 0,
)

@Serializable
data class TableRequest(
    val name: String,
    val capacity: Int? = null,
    val notes: String? = null,
)
