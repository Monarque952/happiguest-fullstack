package com.happiguest.feature.invitations

import com.happiguest.data.fake.FakeAuditRepository
import com.happiguest.data.fake.FakeAuthRepository
import com.happiguest.data.fake.FakeCheckInRepository
import com.happiguest.data.fake.FakeInvitationRepository
import com.happiguest.data.fake.FakeTableRepository
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.InvitationType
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

    private class FailingStatusRepository : InvitationRepository by FakeInvitationRepository(FakeTableRepository()) {
        override suspend fun updateStatus(id: String, newStatus: InvitationStatus, reason: String): Result<Invitation> =
            Result.failure(IllegalStateException("status failed"))
    }
}
