package com.happiguest.backend.statistics

import kotlinx.serialization.Serializable

@Serializable
data class DashboardStatistics(
    val invitationsTotal: Int,
    val peopleExpected: Int,
    val peopleAdmitted: Int,
    val peopleRemaining: Int,
    val invitationsActive: Int,
    val invitationsPartiallyUsed: Int,
    val invitationsUsed: Int,
    val invitationsBlocked: Int,
    val invitationsCancelled: Int,
    val refusedAttempts: Int,
)
