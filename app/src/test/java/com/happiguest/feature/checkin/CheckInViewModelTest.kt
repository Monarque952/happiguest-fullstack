package com.happiguest.feature.checkin

import com.happiguest.data.fake.FakeAuditRepository
import com.happiguest.data.fake.FakeAuthRepository
import com.happiguest.data.fake.FakeCheckInRepository
import com.happiguest.data.fake.FakeInvitationRepository
import com.happiguest.data.fake.FakeTableRepository
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationType
import com.happiguest.domain.repository.CheckInRepository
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
class CheckInViewModelTest {
    @Test
    fun reverseSuccessClearsProcessingAndCallsSuccess() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("supervisor.ruth", "supervisor123")
        val invitations = FakeInvitationRepository(FakeTableRepository())
        val invitation = invitations.createInvitation(Invitation("reverse-vm", "REVERSE-VM", "Reverse", InvitationType.SINGLE, 1)).getOrThrow()
        val checks = FakeCheckInRepository(invitations, audit)
        checks.performCheckIn(invitation.qrValue, 1, "agent", "Agent", "vm-reverse-intent")
        val checkIn = checks.getCheckInsByInvitation(invitation.id).getOrThrow().single()
        val viewModel = CheckInViewModel(checks, invitations, audit, auth)
        var succeeded = false

        viewModel.reverseCheckIn(checkIn.id, "Correction", "supervisor", "Supervisor", { succeeded = true }, onError = { throw AssertionError(it) })
        advanceUntilIdle()

        assertTrue(succeeded)
        assertEquals(false, viewModel.uiState.value.isLoading)
        Dispatchers.resetMain()
    }

    @Test
    fun reverseFailureClearsProcessingAndCallsError() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("supervisor.ruth", "supervisor123")
        val invitations = FakeInvitationRepository(FakeTableRepository())
        val checks = FailingReverseRepository(invitations, audit)
        val viewModel = CheckInViewModel(checks, invitations, audit, auth)
        var message: String? = null

        viewModel.reverseCheckIn("missing", "Correction", "supervisor", "Supervisor", {}, { message = it })
        advanceUntilIdle()

        assertEquals("reverse failed", message)
        assertEquals(false, viewModel.uiState.value.isLoading)
        Dispatchers.resetMain()
    }

    private class FailingReverseRepository(
        invitations: com.happiguest.domain.repository.InvitationRepository,
        audit: com.happiguest.domain.repository.AuditRepository
    ) : CheckInRepository by FakeCheckInRepository(invitations, audit) {
        override suspend fun reverseCheckIn(checkInId: String, reason: String, agentId: String, agentName: String) =
            Result.failure<com.happiguest.domain.model.CheckIn>(IllegalStateException("reverse failed"))
    }
}
