package com.happiguest.data.fake

import com.happiguest.domain.model.CheckInStatus
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.Statistics
import com.happiguest.domain.model.TableStat
import com.happiguest.domain.repository.StatisticsRepository
import com.happiguest.domain.repository.CheckInRepository
import com.happiguest.domain.repository.InvitationRepository
import com.happiguest.domain.repository.TableRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class FakeStatisticsRepository(
    private val invitationRepository: InvitationRepository,
    private val checkInRepository: CheckInRepository,
    private val tableRepository: TableRepository
) : StatisticsRepository {

    override fun observeStatistics(): Flow<Statistics> {
        return combine(
            invitationRepository.observeInvitations(),
            checkInRepository.observeCheckIns(),
            tableRepository.observeTables()
        ) { invitations, checkIns, tables ->
            calculateStats(invitations, checkIns, tables)
        }
    }

    override suspend fun getStatistics(): Result<Statistics> {
        val invitations = invitationRepository.getInvitations().getOrDefault(emptyList())
        val checkIns = checkInRepository.getCheckIns().getOrDefault(emptyList())
        val tables = tableRepository.getTables().getOrDefault(emptyList())
        return Result.success(calculateStats(invitations, checkIns, tables))
    }

    private fun calculateStats(
        invitations: List<com.happiguest.domain.model.Invitation>,
        checkIns: List<com.happiguest.domain.model.CheckIn>,
        tables: List<com.happiguest.domain.model.EventTable>
    ): Statistics {
        val totalInvitations = invitations.size
        val expectedGuests = invitations.sumOf { it.capacity }
        val admittedGuests = invitations.sumOf { it.admittedCount }
        val remainingGuests = (expectedGuests - admittedGuests).coerceAtLeast(0)

        val active = invitations.count { it.computedStatus == InvitationStatus.ACTIVE }
        val partial = invitations.count { it.computedStatus == InvitationStatus.PARTIALLY_USED }
        val used = invitations.count { it.computedStatus == InvitationStatus.USED }
        val blocked = invitations.count { it.computedStatus == InvitationStatus.BLOCKED }
        val cancelled = invitations.count { it.computedStatus == InvitationStatus.CANCELLED }

        val refusedCount = checkIns.count { it.status == CheckInStatus.REFUSED || it.status == CheckInStatus.INCIDENT }

        val tableStatsList = tables.map { table ->
            val tableInvs = invitations.filter { it.tableId == table.id }
            TableStat(
                tableId = table.id,
                tableName = table.name,
                capacity = table.capacity,
                assignedCount = tableInvs.sumOf { it.capacity },
                admittedCount = tableInvs.sumOf { it.admittedCount }
            )
        }

        return Statistics(
            totalInvitations = totalInvitations,
            expectedGuests = expectedGuests,
            admittedGuests = admittedGuests,
            remainingGuests = remainingGuests,
            activeInvitations = active,
            partiallyUsedInvitations = partial,
            usedInvitations = used,
            blockedInvitations = blocked,
            cancelledInvitations = cancelled,
            refusedAttempts = refusedCount,
            tableStats = tableStatsList
        )
    }

}
