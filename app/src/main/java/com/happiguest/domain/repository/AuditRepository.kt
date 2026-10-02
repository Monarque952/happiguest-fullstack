package com.happiguest.domain.repository

import com.happiguest.domain.model.AuditAction
import com.happiguest.domain.model.AuditLog
import kotlinx.coroutines.flow.Flow

interface AuditRepository {
    fun observeAuditLogs(): Flow<List<AuditLog>>
    suspend fun getAuditLogs(): Result<List<AuditLog>>
    suspend fun recordLog(
        userId: String,
        userName: String,
        action: AuditAction,
        invitationId: String? = null,
        invitationName: String? = null,
        description: String
    ): Result<AuditLog>
    suspend fun searchLogs(
        query: String,
        actionFilter: AuditAction? = null
    ): Result<List<AuditLog>>
    suspend fun resetDemoData(): Result<Unit> = Result.success(Unit)
    suspend fun clearCachedData() {}
}
