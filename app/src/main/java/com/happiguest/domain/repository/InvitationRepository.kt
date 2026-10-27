package com.happiguest.domain.repository

import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.InvitationType
import kotlinx.coroutines.flow.Flow

interface InvitationRepository {
    fun observeInvitations(): Flow<List<Invitation>>
    suspend fun getInvitations(): Result<List<Invitation>>
    suspend fun getInvitationById(id: String): Result<Invitation>
    suspend fun findByQr(qrValue: String): Result<Invitation?>
    suspend fun searchInvitations(
        query: String,
        typeFilter: InvitationType? = null,
        statusFilter: InvitationStatus? = null
    ): Result<List<Invitation>>
    suspend fun searchInvitationsForCheckIn(
        query: String,
        page: Int = 0,
        limit: Int = 20,
    ): Result<List<Invitation>> = searchInvitations(query).map {
        val safeLimit = limit.coerceAtLeast(1)
        it.drop(page.coerceAtLeast(0) * safeLimit).take(safeLimit)
    }
    suspend fun createInvitation(invitation: Invitation): Result<Invitation>
    suspend fun updateInvitation(invitation: Invitation): Result<Invitation>
    suspend fun updateStatus(id: String, newStatus: InvitationStatus, reason: String): Result<Invitation>
    suspend fun getInvitationsByTable(tableId: String): Result<List<Invitation>>
    suspend fun recordAdmission(invitationId: String, count: Int): Result<Invitation>
    suspend fun reverseAdmission(invitationId: String, count: Int): Result<Invitation>
    suspend fun resetDemoData(): Result<Unit> = Result.success(Unit)
    suspend fun clearCachedData() {}
}
