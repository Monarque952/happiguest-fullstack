package com.happiguest.data.fake

import com.happiguest.domain.model.EventTable
import com.happiguest.domain.repository.TableRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FakeTableRepository : TableRepository {

    private val mutex = Mutex()
    private val _tables = MutableStateFlow<List<EventTable>>(DemoData.demoTables)

    override fun observeTables(): Flow<List<EventTable>> = _tables.asStateFlow()

    override suspend fun getTables(): Result<List<EventTable>> = mutex.withLock {
        Result.success(_tables.value)
    }

    override suspend fun getTableById(id: String): Result<EventTable> = mutex.withLock {
        val table = _tables.value.find { it.id == id }
        if (table != null) {
            Result.success(table)
        } else {
            Result.failure(NoSuchElementException("Table non trouvée pour l'ID: $id"))
        }
    }

    override suspend fun createTable(table: EventTable): Result<EventTable> = mutex.withLock {
        val newId = if (table.id.isBlank()) "tbl-${System.currentTimeMillis()}" else table.id
        val newTable = table.copy(id = newId)
        _tables.value = _tables.value + newTable
        Result.success(newTable)
    }

    override suspend fun updateTable(table: EventTable): Result<EventTable> = mutex.withLock {
        val current = _tables.value
        val index = current.indexOfFirst { it.id == table.id }
        if (index != -1) {
            val updated = current.toMutableList()
            updated[index] = table
            _tables.value = updated
            Result.success(table)
        } else {
            Result.failure(NoSuchElementException("Table non trouvée pour modification: ${table.id}"))
        }
    }

    override suspend fun deleteTable(id: String): Result<Unit> = mutex.withLock {
        val current = _tables.value
        if (current.any { it.id == id }) {
            _tables.value = current.filterNot { it.id == id }
            Result.success(Unit)
        } else {
            Result.failure(NoSuchElementException("Table introuvable pour suppression: $id"))
        }
    }

    override suspend fun updateTableCounts(tableId: String, invitationsCount: Int, assignedGuestsCount: Int): Result<EventTable> = mutex.withLock {
        val current = _tables.value
        val index = current.indexOfFirst { it.id == tableId }
        if (index != -1) {
            val updated = current.toMutableList()
            val existing = updated[index]
            val newTable = existing.copy(
                invitationCount = invitationsCount,
                assignedGuestsCount = assignedGuestsCount
            )
            updated[index] = newTable
            _tables.value = updated
            Result.success(newTable)
        } else {
            Result.failure(NoSuchElementException("Table $tableId non trouvée"))
        }
    }

    override suspend fun resetDemoData(): Result<Unit> = mutex.withLock {
        _tables.value = DemoData.initialTables()
        Result.success(Unit)
    }

}
