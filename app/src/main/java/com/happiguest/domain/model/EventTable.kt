package com.happiguest.domain.model

data class EventTable(
    val id: String,
    val name: String,
    val capacity: Int? = null,
    val notes: String = "",
    val invitationCount: Int = 0,
    val assignedGuestsCount: Int = 0
)
