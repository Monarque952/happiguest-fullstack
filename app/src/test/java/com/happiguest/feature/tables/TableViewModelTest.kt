package com.happiguest.feature.tables

import com.happiguest.data.fake.FakeAuditRepository
import com.happiguest.data.fake.FakeAuthRepository
import com.happiguest.data.fake.FakeInvitationRepository
import com.happiguest.data.fake.FakeTableRepository
import com.happiguest.domain.model.EventTable
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationType
import com.happiguest.domain.repository.InvitationRepository
import com.happiguest.domain.repository.TableRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TableViewModelTest {
    @Test
    fun changingTableSearchUsesLoadedDataWithoutAnotherNetworkFetch() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val delegate = FakeTableRepository()
        val repository = CountingTableRepository(delegate)
        val vm = TableViewModel(
            tableRepository = repository,
            invitationRepository = FakeInvitationRepository(delegate),
            auditRepository = FakeAuditRepository(),
            authRepository = FakeAuthRepository(FakeAuditRepository()),
        )
        advanceUntilIdle()
        val initialFetches = repository.fetchCalls

        vm.updateSearchQuery("Table 12")
        advanceUntilIdle()

        assertEquals(initialFetches, repository.fetchCalls)
        assertEquals(1, vm.listState.value.tables.count { it.name.startsWith("Table 12") })
        Dispatchers.resetMain()
    }

    @Test
    fun tableDetailKeepsTableVisibleWhenInvitationLoadingFails() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val tables = FakeTableRepository()
        val table = tables.getTables().getOrThrow().first()
        val vm = TableViewModel(
            tableRepository = tables,
            invitationRepository = FailingTableInvitations(),
            auditRepository = FakeAuditRepository(),
            authRepository = FakeAuthRepository(FakeAuditRepository()),
        )

        vm.loadTableDetail(table.id)
        advanceUntilIdle()

        assertEquals(table.id, vm.detailState.value.table?.id)
        assertEquals("table invitations unavailable", vm.detailState.value.errorMessage)
        assertEquals(false, vm.detailState.value.isLoading)
        Dispatchers.resetMain()
    }

    private class CountingTableRepository(
        private val delegate: TableRepository,
    ) : TableRepository by delegate {
        var fetchCalls = 0

        override suspend fun getTables(): Result<List<EventTable>> {
            fetchCalls++
            return delegate.getTables()
        }
    }

    private class FailingTableInvitations : InvitationRepository by FakeInvitationRepository(FakeTableRepository()) {
        override suspend fun getInvitationsByTable(tableId: String): Result<List<Invitation>> =
            Result.failure(IllegalStateException("table invitations unavailable"))
    }
}
