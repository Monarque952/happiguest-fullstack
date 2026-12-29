package com.happiguest.backend.statistics

import kotlinx.serialization.Serializable

@Serializable
data class InvitationAnalytics(
    val invitationsTotal: Int,
    val invitationsWithUnifiedQr: Int,
    val invitationsWithGuestLink: Int,
    val rsvpPending: Int,
    val rsvpAccepted: Int,
    val rsvpDeclined: Int,
    val confirmedGuests: Int,
    val admittedPeople: Int,
    val refusedAttempts: Int,
    val importedBatches: Int,
    val quotaConsumed: Int,
)
