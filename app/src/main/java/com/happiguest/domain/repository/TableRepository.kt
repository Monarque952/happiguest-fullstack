package com.happiguest.domain.repository

import com.happiguest.domain.model.EventTable
import kotlinx.coroutines.flow.Flow

interface TableRepository {
    fun observeTables(): Flow<List<EventTable>>
    suspend fun getTables(): Result<List<EventTable>>
    suspend fun getTableById(id: String): Result<EventTable>
    suspend fun createTable(table: EventTable): Result<EventTable>
    suspend fun updateTable(table: EventTable): Result<EventTable>
    suspend fun deleteTable(id: String): Result<Unit>
    suspend fun updateTableCounts(tableId: String, invitationsCount: Int, assignedGuestsCount: Int): Result<EventTable>
    suspend fun resetDemoData(): Result<Unit> = Result.success(Unit)
    suspend fun clearCachedData() {}
}
