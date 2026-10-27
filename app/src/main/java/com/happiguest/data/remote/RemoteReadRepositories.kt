package com.happiguest.data.remote

import com.happiguest.domain.model.AuditAction
import com.happiguest.domain.model.AuditLog
import com.happiguest.domain.model.Statistics
import com.happiguest.domain.repository.AuditRepository
import com.happiguest.domain.repository.StatisticsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@kotlinx.serialization.Serializable
data class AuditDto(
    val id: String,
    val actorUserId: String? = null,
    val actorDisplayName: String? = null,
    val action: String,
    val entityType: String? = null,
    val entityId: String? = null,
    val invitationName: String? = null,
    val description: String = "",
    val metadata: String = "",
    val requestId: String = "",
    val createdAt: String,
)

class RemoteAuditRepository(private val client: RemoteHttpClient) : AuditRepository {
    private val logs = MutableStateFlow<List<AuditLog>>(emptyList())

    override fun observeAuditLogs(): Flow<List<AuditLog>> = logs.asStateFlow()

    override suspend fun getAuditLogs(): Result<List<AuditLog>> = runCatchingCancellable {
        fetchAllPages { page ->
            client.get("api/v1/audit", mapOf("page" to page.toString(), "size" to PAGE_SIZE.toString()))
        }.map { it.toDomain() }.also { logs.value = it }
    }

    override suspend fun recordLog(
        userId: String,
        userName: String,
        action: AuditAction,
        invitationId: String?,
        invitationName: String?,
        description: String,
    ): Result<AuditLog> = Result.failure(UnsupportedOperationException("Les audits sont écrits par le backend."))

    override suspend fun searchLogs(query: String, actionFilter: AuditAction?): Result<List<AuditLog>> =
        getAuditLogs().map { list ->
            list.filter { log ->
                (query.isBlank() || log.description.contains(query, true) || log.action.label.contains(query, true)) &&
                    (actionFilter == null || log.action == actionFilter)
            }
        }

    override suspend fun resetDemoData(): Result<Unit> =
        Result.failure(UnsupportedOperationException("Les données de démonstration sont désactivées."))

    override suspend fun clearCachedData() {
        logs.value = emptyList()
    }

    private fun AuditDto.toDomain(): AuditLog = AuditLog(
        id = id,
        timestamp = createdAt.toEpochMillis(),
        userId = actorUserId.orEmpty(),
        userName = actorDisplayName ?: actorUserId.orEmpty(),
        action = AuditAction.entries.firstOrNull { it.name == action } ?: AuditAction.UNKNOWN_QR_SCANNED,
        invitationId = entityId,
        invitationName = invitationName,
        description = description.ifBlank { action },
        metadata = metadata,
        requestId = requestId,
    )

    private suspend fun fetchAllPages(fetch: suspend (page: Int) -> List<AuditDto>): List<AuditDto> {
        val result = mutableListOf<AuditDto>()
        var page = 0
        while (true) {
            val current = fetch(page)
            result += current
            if (current.size < PAGE_SIZE) return result
            page++
        }
    }

    private companion object {
        const val PAGE_SIZE = 100
    }
}
class RemoteStatisticsRepository(private val client: RemoteHttpClient) : StatisticsRepository {
    private val stats = MutableStateFlow(Statistics())

    override fun observeStatistics(): Flow<Statistics> = stats.asStateFlow()

    override suspend fun getStatistics(): Result<Statistics> = runCatchingCancellable {
        client.get<DashboardDto>("api/v1/statistics/dashboard").toDomain().also { stats.value = it }
    }

    override suspend fun clearCachedData() {
        stats.value = Statistics()
    }

    private fun DashboardDto.toDomain(): Statistics = Statistics(
        totalInvitations = invitationsTotal,
        expectedGuests = peopleExpected,
        admittedGuests = peopleAdmitted,
        remainingGuests = peopleRemaining,
        activeInvitations = invitationsActive,
        partiallyUsedInvitations = invitationsPartiallyUsed,
        usedInvitations = invitationsUsed,
        blockedInvitations = invitationsBlocked,
        cancelledInvitations = invitationsCancelled,
        refusedAttempts = refusedAttempts,
    )
}
