package com.happiguest.backend.tickets

import kotlinx.serialization.Serializable

@Serializable
data class ResolvePublicTicketRequest(
    val token: String,
)

@Serializable
data class PublicTicketView(
    val eventId: String,
    val eventName: String,
    val categoryName: String,
    val publicReference: String,
    val status: String,
    val issuedAt: String,
    val holderName: String? = null,
)
