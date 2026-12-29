package com.happiguest.backend.tickets

import kotlinx.serialization.Serializable

@Serializable
data class TicketCategoryRequest(
    val code: String,
    val name: String,
    val kind: String,
    val currency: String,
    val priceMinor: Long,
    val capacity: Int? = null,
    val saleStartsAt: String? = null,
    val saleEndsAt: String? = null,
    val status: String = "DRAFT",
    val transferPolicy: String = "NON_TRANSFERABLE",
)

@Serializable
data class TicketCategoryView(
    val id: String,
    val eventId: String,
    val code: String,
    val name: String,
    val kind: String,
    val currency: String,
    val priceMinor: Long,
    val capacity: Int? = null,
    val reservedCount: Int,
    val issuedCount: Int,
    val saleStartsAt: String? = null,
    val saleEndsAt: String? = null,
    val status: String,
    val transferPolicy: String,
)

@Serializable
data class TicketOrderLineRequest(
    val categoryId: String,
    val quantity: Int,
)

@Serializable
data class TicketOrderRequest(
    val requestKey: String,
    val lines: List<TicketOrderLineRequest>,
)

@Serializable
data class TicketView(
    val id: String,
    val categoryId: String,
    val publicReference: String,
    val status: String,
    val issuedAt: String,
    val credentialUrl: String? = null,
)

@Serializable
data class TicketOrderView(
    val id: String,
    val eventId: String,
    val status: String,
    val currency: String,
    val totalMinor: Long,
    val expiresAt: String? = null,
    val tickets: List<TicketView> = emptyList(),
)

@Serializable
data class TicketOrderStatusRequest(
    val reason: String? = null,
)

@Serializable
data class TicketTransferRequest(
    val holderName: String,
    val holderEmail: String? = null,
)

@Serializable
data class TicketCheckInResponse(
    val checkInId: String,
    val ticketId: String,
    val status: String,
    val createdAt: String,
)
