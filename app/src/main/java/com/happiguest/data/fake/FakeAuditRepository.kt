package com.happiguest.data.fake

import com.happiguest.domain.model.AuditAction
import com.happiguest.domain.model.AuditLog
import com.happiguest.domain.repository.AuditRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FakeAuditRepository : AuditRepository {

    private val mutex = Mutex()
    private val _logs = MutableStateFlow<List<AuditLog>>(DemoData.initialAuditLogs())

    override fun observeAuditLogs(): Flow<List<AuditLog>> = _logs.asStateFlow()

    override suspend fun getAuditLogs(): Result<List<AuditLog>> = mutex.withLock {
        Result.success(_logs.value)
    }

    override suspend fun recordLog(
        userId: String,
        userName: String,
        action: AuditAction,
        invitationId: String?,
        invitationName: String?,
        description: String
    ): Result<AuditLog> = mutex.withLock {
        val newLog = AuditLog(
            id = "aud-${System.currentTimeMillis()}-${(100..999).random()}",
            timestamp = System.currentTimeMillis(),
            userId = userId,
            userName = userName,
            action = action,
            invitationId = invitationId,
            invitationName = invitationName,
            description = description
        )
        _logs.value = listOf(newLog) + _logs.value
        Result.success(newLog)
    }

    override suspend fun searchLogs(
        query: String,
        actionFilter: AuditAction?
    ): Result<List<AuditLog>> = mutex.withLock {
        val q = query.trim().lowercase()
        val filtered = _logs.value.filter { log ->
            val matchesQuery = if (q.isBlank()) true else {
                log.userName.lowercase().contains(q) ||
                        log.description.lowercase().contains(q) ||
                        (log.invitationName?.lowercase()?.contains(q) == true) ||
                        log.action.label.lowercase().contains(q)
            }
            val matchesAction = actionFilter == null || log.action == actionFilter
            matchesQuery && matchesAction
        }
        Result.success(filtered)
    }

    override suspend fun resetDemoData(): Result<Unit> = mutex.withLock {
        _logs.value = DemoData.initialAuditLogs()
        Result.success(Unit)
    }

}
