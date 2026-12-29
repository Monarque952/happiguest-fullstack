package com.happiguest.backend.operations

import kotlinx.serialization.Serializable

@Serializable
data class EventTaskRequest(
    val title: String,
    val description: String? = null,
    val status: String = "TODO",
    val priority: String = "NORMAL",
    val dueAt: String? = null,
    val assigneeUserId: String? = null,
)

@Serializable
data class EventTaskView(
    val id: String,
    val eventId: String,
    val title: String,
    val description: String? = null,
    val status: String,
    val priority: String,
    val dueAt: String? = null,
    val assigneeUserId: String? = null,
)

@Serializable
data class EventProviderRequest(
    val name: String,
    val category: String,
    val contactName: String? = null,
    val contactPhone: String? = null,
    val contactEmail: String? = null,
    val status: String = "PLANNED",
    val notes: String? = null,
)

@Serializable
data class EventProviderView(
    val id: String,
    val eventId: String,
    val name: String,
    val category: String,
    val contactName: String? = null,
    val contactPhone: String? = null,
    val contactEmail: String? = null,
    val status: String,
    val notes: String? = null,
)

@Serializable
data class EventResourceRequest(
    val name: String,
    val kind: String,
    val capacity: Int,
    val currency: String,
    val unitCostMinor: Long = 0,
    val status: String = "AVAILABLE",
)

@Serializable
data class EventResourceView(
    val id: String,
    val eventId: String,
    val name: String,
    val kind: String,
    val capacity: Int,
    val currency: String,
    val unitCostMinor: Long,
    val status: String,
)

@Serializable
data class ResourceReservationRequest(
    val requestKey: String,
    val resourceId: String,
    val providerId: String? = null,
    val quantity: Int,
    val startsAt: String,
    val endsAt: String,
    val status: String = "REQUESTED",
)

@Serializable
data class ResourceReservationView(
    val id: String,
    val eventId: String,
    val resourceId: String,
    val providerId: String? = null,
    val quantity: Int,
    val startsAt: String,
    val endsAt: String,
    val currency: String,
    val quotedTotalMinor: Long,
    val status: String,
)

@Serializable
data class OperationsSummaryView(
    val tasksTodo: Int,
    val tasksInProgress: Int,
    val tasksDone: Int,
    val providersConfirmed: Int,
    val activeResources: Int,
    val reservationsRequested: Int,
    val reservationsConfirmed: Int,
    val ticketsIssued: Int,
    val ticketsUsed: Int,
    val ticketsRevoked: Int,
)
