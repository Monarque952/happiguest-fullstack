package com.happiguest.domain.repository

import com.happiguest.domain.model.CheckIn
import com.happiguest.domain.model.CheckInResult
import com.happiguest.domain.model.CheckInStatus
import kotlinx.coroutines.flow.Flow

interface CheckInRepository {
    fun observeCheckIns(): Flow<List<CheckIn>>
    suspend fun getCheckIns(): Result<List<CheckIn>>
    suspend fun getCheckInsByInvitation(invitationId: String): Result<List<CheckIn>>
    suspend fun performCheckIn(
        qrValue: String,
        countToAdmit: Int,
        agentId: String,
        agentName: String,
        idempotencyKey: String,
        notes: String? = null
    ): CheckInResult
    suspend fun performManualCheckIn(
        invitationId: String,
        countToAdmit: Int,
        agentId: String,
        agentName: String,
        idempotencyKey: String,
        notes: String? = null
    ): CheckInResult
    suspend fun recordRefusal(
        qrValue: String,
        reason: String,
        agentId: String,
        agentName: String,
        idempotencyKey: String,
        invitationId: String? = null,
        invitationName: String? = null
    ): Result<CheckIn>
    suspend fun reverseCheckIn(
        checkInId: String,
        reason: String,
        agentId: String,
        agentName: String
    ): Result<CheckIn>
    suspend fun searchCheckIns(
        query: String,
        statusFilter: CheckInStatus? = null
    ): Result<List<CheckIn>>
    suspend fun resetDemoData(): Result<Unit> = Result.success(Unit)
    suspend fun clearCachedData() {}
}
