package com.happiguest.feature.invitations

import com.happiguest.data.fake.FakeAuditRepository
import com.happiguest.data.fake.FakeAuthRepository
import com.happiguest.data.fake.FakeCheckInRepository
import com.happiguest.data.fake.FakeInvitationRepository
import com.happiguest.data.fake.FakeTableRepository
import com.happiguest.domain.repository.CheckInRepository
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.InvitationType
import com.happiguest.domain.model.EventTable
import com.happiguest.domain.repository.TableRepository
import com.happiguest.domain.repository.InvitationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class InvitationViewModelTest {
    @Test
    fun adminCanCancelInvitationSuccessfully() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("admin.landry", "admin123")
        val tables = FakeTableRepository()
        val invitations = FakeInvitationRepository(tables)
        val created = invitations.createInvitation(Invitation("cancel-vm", "CANCEL-VM", "Cancel", InvitationType.SINGLE, 1)).getOrThrow()
        val vm = InvitationViewModel(invitations, tables, FakeCheckInRepository(invitations, audit), audit, auth)
        var success = false

        vm.changeStatus(created.id, InvitationStatus.CANCELLED, "Erreur de préparation", { success = true }, onError = { throw AssertionError(it) })
        advanceUntilIdle()

        assertTrue(success)
        assertEquals(InvitationStatus.CANCELLED, invitations.getInvitationById(created.id).getOrThrow().status)
        Dispatchers.resetMain()
    }

    @Test
    fun statusFailureIsReturnedToUiAndDoesNotPretendSuccess() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("admin.landry", "admin123")
        val tables = FakeTableRepository()
        val invitations = FailingStatusRepository()
        val vm = InvitationViewModel(invitations, tables, FakeCheckInRepository(invitations, audit), audit, auth)
        var message: String? = null

        vm.changeStatus("missing", InvitationStatus.CANCELLED, "Erreur", {}, { message = it })
        advanceUntilIdle()

        assertEquals("status failed", message)
        Dispatchers.resetMain()
    }

    @Test
    fun usedStatusCannotBeSetThroughStatusAction() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("admin.landry", "admin123")
        val tables = FakeTableRepository()
        val invitations = FakeInvitationRepository(tables)
        val created = invitations.createInvitation(
            Invitation("status-vm", "STATUS-VM", "Status", InvitationType.SINGLE, 1)
        ).getOrThrow()
        val vm = InvitationViewModel(invitations, tables, FakeCheckInRepository(invitations, audit), audit, auth)
        var message: String? = null

        vm.changeStatus(created.id, InvitationStatus.USED, "Invalid transition", {}, onError = { message = it })
        advanceUntilIdle()

        assertEquals("Action non autorisée pour ce rôle.", message)
        assertEquals(InvitationStatus.ACTIVE, invitations.getInvitationById(created.id).getOrThrow().status)
        Dispatchers.resetMain()
    }

    @Test
    fun coupleCapacityRemainsConfigurableAboveItsDefault() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("admin.landry", "admin123")
        val tables = FakeTableRepository()
        val invitations = FakeInvitationRepository(tables)
        val vm = InvitationViewModel(invitations, tables, FakeCheckInRepository(invitations, audit), audit, auth)
        var error: String? = null

        vm.saveInvitation(
            id = null,
            qrValue = "COUPLE-CAPACITY-3",
            displayName = "Couple extensible",
            type = InvitationType.COUPLE,
            capacity = 3,
            tableId = "",
            tableName = "",
            phone = "",
            notes = "",
            guestDrafts = emptyList(),
            onSuccess = {},
            onError = { error = it },
        )
        advanceUntilIdle()

        assertEquals(null, error)
        assertEquals(3, invitations.findByQr("COUPLE-CAPACITY-3").getOrThrow()!!.capacity)
        Dispatchers.resetMain()
    }

    @Test
    fun initialLoadFetchesTablesBeforeObservingThem() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        val tableRepository = RecordingTableRepository()
        val invitations = FakeInvitationRepository(tableRepository)

        InvitationViewModel(invitations, tableRepository, FakeCheckInRepository(invitations, audit), audit, auth)
        advanceUntilIdle()

        assertEquals(1, tableRepository.fetchCalls)
        Dispatchers.resetMain()
    }

    @Test
    fun tableLoadFailureIsExposedToTheInvitationForm() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        val tableRepository = FailingTableRepository()
        val invitations = FakeInvitationRepository(tableRepository)

        val vm = InvitationViewModel(invitations, tableRepository, FakeCheckInRepository(invitations, audit), audit, auth)
        advanceUntilIdle()

        assertEquals("tables unavailable", vm.availableTablesError.value)
        Dispatchers.resetMain()
    }

    @Test
    fun changingInvitationSearchUsesLoadedDataWithoutAnotherNetworkFetch() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        val delegate = FakeInvitationRepository(FakeTableRepository())
        delegate.createInvitation(Invitation("search-vm", "SEARCH-VM", "Makangila", InvitationType.COUPLE, 2))
        val repository = CountingInvitationRepository(delegate)
        val tables = FakeTableRepository()
        val vm = InvitationViewModel(repository, tables, FakeCheckInRepository(repository, audit), audit, auth)
        advanceUntilIdle()
        val initialFetches = repository.fetchCalls

        vm.updateSearchQuery("Makangila")
        advanceUntilIdle()

        assertEquals(initialFetches, repository.fetchCalls)
        assertEquals(1, vm.listState.value.invitations.size)
        Dispatchers.resetMain()
    }

    @Test
    fun invitationDetailKeepsInvitationVisibleWhenHistoryFails() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val tables = FakeTableRepository()
        val invitations = FakeInvitationRepository(tables)
        val created = invitations.createInvitation(
            Invitation("detail-error", "DETAIL-ERROR", "History error", InvitationType.SINGLE, 1)
        ).getOrThrow()
        val vm = InvitationViewModel(
            invitations,
            tables,
            FailingHistoryRepository(FakeCheckInRepository(invitations, audit)),
            audit,
            FakeAuthRepository(audit),
        )

        vm.loadInvitationDetail(created.id)
        advanceUntilIdle()

        assertEquals(created.id, vm.detailState.value.invitation?.id)
        assertEquals("history unavailable", vm.detailState.value.errorMessage)
        assertEquals(false, vm.detailState.value.isLoading)
        Dispatchers.resetMain()
    }

    private class FailingStatusRepository : InvitationRepository by FakeInvitationRepository(FakeTableRepository()) {
        override suspend fun updateStatus(id: String, newStatus: InvitationStatus, reason: String): Result<Invitation> =
            Result.failure(IllegalStateException("status failed"))
    }

    private class RecordingTableRepository(
        private val delegate: FakeTableRepository = FakeTableRepository(),
    ) : TableRepository by delegate {
        var fetchCalls = 0
        override suspend fun getTables(): Result<List<EventTable>> {
            fetchCalls++
            return delegate.getTables()
        }
    }

    private class FailingTableRepository(
        private val delegate: FakeTableRepository = FakeTableRepository(),
    ) : TableRepository by delegate {
        override suspend fun getTables(): Result<List<EventTable>> =
            Result.failure(IllegalStateException("tables unavailable"))
    }

    private class CountingInvitationRepository(
        private val delegate: InvitationRepository,
    ) : InvitationRepository by delegate {
        var fetchCalls = 0

        override suspend fun getInvitations(): Result<List<Invitation>> {
            fetchCalls++
            return delegate.getInvitations()
        }
    }

    private class FailingHistoryRepository(
        private val delegate: CheckInRepository,
    ) : CheckInRepository by delegate {
        override suspend fun getCheckInsByInvitation(invitationId: String): Result<List<com.happiguest.domain.model.CheckIn>> =
            Result.failure(IllegalStateException("history unavailable"))
    }
}
