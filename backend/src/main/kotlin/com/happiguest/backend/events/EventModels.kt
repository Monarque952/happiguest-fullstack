package com.happiguest.backend.events

import kotlinx.serialization.Serializable

@Serializable
enum class EventStatus {
    DRAFT,
    ACTIVE,
    ARCHIVED,
}

@Serializable
data class EventDto(
    val id: String,
    val organizationId: String,
    val name: String,
    val status: EventStatus,
    val startsAt: String? = null,
    val endsAt: String? = null,
    val timeZone: String = "UTC",
    val eventType: String = "OTHER",
)

@Serializable
data class CreateEventRequest(
    val name: String,
    val startsAt: String? = null,
    val endsAt: String? = null,
    val timeZone: String = "UTC",
    val eventType: String = "OTHER",
    val startsLocal: String? = null,
    val endsLocal: String? = null,
)

@Serializable
data class UpdateEventRequest(
    val name: String,
    val startsAt: String? = null,
    val endsAt: String? = null,
)
