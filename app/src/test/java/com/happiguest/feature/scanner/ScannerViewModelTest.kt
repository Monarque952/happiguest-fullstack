package com.happiguest.feature.scanner

import com.happiguest.data.fake.FakeAuditRepository
import com.happiguest.data.fake.FakeAuthRepository
import com.happiguest.data.fake.FakeCheckInRepository
import com.happiguest.data.fake.FakeInvitationRepository
import com.happiguest.data.fake.FakeTableRepository
import com.happiguest.domain.model.CheckIn
import com.happiguest.domain.model.CheckInResult
import com.happiguest.domain.model.UserRole
import com.happiguest.domain.repository.CheckInRepository
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ScannerViewModelTest {
    @Test
    fun agentCannotActivatePreparationMode() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("agent.jean", "agent123")
        val invitations = FakeInvitationRepository(FakeTableRepository())
        val viewModel = ScannerViewModel(invitations, FakeCheckInRepository(invitations, audit), auth)

        viewModel.setScannerMode(ScannerMode.PREPARATION)
        advanceUntilIdle()

        assertEquals(ScannerMode.ACCESS_CONTROL, viewModel.uiState.value.scannerMode)
        assertEquals(UserRole.AGENT, auth.getCurrentUser()!!.role)
        Dispatchers.resetMain()
    }

    @Test
    fun preparationModeIsResetWhenAdminLogsOutAndAgentLogsIn() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("admin.landry", "admin123")
        val invitations = FakeInvitationRepository(FakeTableRepository())
        val viewModel = ScannerViewModel(invitations, FakeCheckInRepository(invitations, audit), auth)

        viewModel.setScannerMode(ScannerMode.PREPARATION)
        advanceUntilIdle()
        assertEquals(ScannerMode.PREPARATION, viewModel.uiState.value.scannerMode)

        auth.logout()
        viewModel.onSessionChanged(null)
        auth.login("agent.jean", "agent123")
        viewModel.onSessionChanged(auth.getCurrentUser())
        advanceUntilIdle()

        assertEquals(ScannerMode.ACCESS_CONTROL, viewModel.uiState.value.scannerMode)
        viewModel.onQrScanned("UNKNOWN-QR")
        advanceUntilIdle()
        assertEquals(ScannerMode.ACCESS_CONTROL, viewModel.uiState.value.scannerMode)
        assertEquals(ScannerMode.ACCESS_CONTROL, viewModel.uiState.value.lastHandledMode)
        Dispatchers.resetMain()
    }

    @Test
    fun recordRefusalSuccessCallsCompletionOnlyAfterRepositorySuccess() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("agent.jean", "agent123")
        val invitations = FakeInvitationRepository(FakeTableRepository())
        val viewModel = ScannerViewModel(
            invitations,
            FakeCheckInRepository(invitations, audit),
            auth
        )
        viewModel.setPendingQr("REFUSAL-SUCCESS")
        var completed = false

        viewModel.recordRefusal(
            "Incident",
            onCompleted = { completed = true },
            onError = { throw AssertionError(it) }
        )
        advanceUntilIdle()

        assertTrue(completed)
        assertFalse(viewModel.uiState.value.isProcessing)
        assertTrue(viewModel.uiState.value.checkInResult is CheckInResult.Error)
        Dispatchers.resetMain()
    }

    @Test
    fun recordRefusalFailureDoesNotCallCompletionAndLeavesRetryableState() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("agent.jean", "agent123")
        val invitations = FakeInvitationRepository(FakeTableRepository())
        val viewModel = ScannerViewModel(
            invitations,
            FailingRefusalRepository(invitations, audit),
            auth
        )
        viewModel.setPendingQr("REFUSAL-FAILURE")
        var completed = false

        var errorMessage: String? = null
        viewModel.recordRefusal(
            "Incident",
            onCompleted = { completed = true },
            onError = { errorMessage = it }
        )
        advanceUntilIdle()

        assertFalse(completed)
        assertFalse(viewModel.uiState.value.isProcessing)
        assertTrue(viewModel.uiState.value.checkInResult is CheckInResult.Error)
        assertEquals("refusal failed", errorMessage)
        assertEquals("refusal failed", viewModel.uiState.value.operationError)
        Dispatchers.resetMain()
    }

    private class FailingRefusalRepository(
        invitations: com.happiguest.domain.repository.InvitationRepository,
        audit: com.happiguest.domain.repository.AuditRepository
    ) : CheckInRepository by FakeCheckInRepository(invitations, audit) {
        override suspend fun recordRefusal(
            qrValue: String,
            reason: String,
            agentId: String,
            agentName: String,
            idempotencyKey: String,
            invitationId: String?,
            invitationName: String?
        ): Result<CheckIn> = Result.failure(IllegalStateException("refusal failed"))
    }
}
