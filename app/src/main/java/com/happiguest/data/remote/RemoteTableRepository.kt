package com.happiguest.data.remote

import com.happiguest.domain.model.EventTable
import com.happiguest.domain.repository.TableRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class RemoteTableRepository(private val client: RemoteHttpClient) : TableRepository {
    private val tables = MutableStateFlow<List<EventTable>>(emptyList())

    override fun observeTables(): Flow<List<EventTable>> = tables.asStateFlow()

    override suspend fun getTables(): Result<List<EventTable>> = runCatchingCancellable {
        client.get<List<TableDto>>("api/v1/tables").map { it.toDomainTable() }.also { tables.value = it }
    }

    override suspend fun getTableById(id: String): Result<EventTable> = runCatchingCancellable {
        client.get<TableDto>("api/v1/tables/${id}").toDomainTable().also { replace(it) }
    }

    override suspend fun createTable(table: EventTable): Result<EventTable> = runCatchingCancellable {
        client.post<TableDto>("api/v1/tables", TableRequestDto(table.name, table.capacity, table.notes)).toDomainTable().also { replace(it) }
    }

    override suspend fun updateTable(table: EventTable): Result<EventTable> = runCatchingCancellable {
        client.patch<TableDto>("api/v1/tables/${table.id}", TableRequestDto(table.name, table.capacity, table.notes)).toDomainTable().also { replace(it) }
    }

    override suspend fun deleteTable(id: String): Result<Unit> = runCatchingCancellable {
        client.delete<Unit>("api/v1/tables/${id}")
        tables.value = tables.value.filterNot { it.id == id }
    }

    override suspend fun updateTableCounts(tableId: String, invitationsCount: Int, assignedGuestsCount: Int): Result<EventTable> =
        getTableById(tableId)

    override suspend fun resetDemoData(): Result<Unit> =
        Result.failure(UnsupportedOperationException("Les données de démonstration sont désactivées."))

    override suspend fun clearCachedData() {
        tables.value = emptyList()
    }

    private fun replace(table: EventTable) {
        tables.value = tables.value.filterNot { it.id == table.id } + table
    }
}
