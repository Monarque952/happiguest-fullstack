package com.happiguest.feature.scanner

import androidx.lifecycle.SavedStateHandle
import com.happiguest.data.fake.FakeAuditRepository
import com.happiguest.data.fake.FakeAuthRepository
import com.happiguest.data.fake.FakeCheckInRepository
import com.happiguest.data.fake.FakeInvitationRepository
import com.happiguest.data.fake.FakeTableRepository
import com.happiguest.data.remote.RemoteNetworkException
import com.happiguest.domain.model.CheckIn
import com.happiguest.domain.model.CheckInResult
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationType
import com.happiguest.domain.model.UserRole
import com.happiguest.domain.repository.CheckInRepository
import com.happiguest.domain.repository.InvitationRepository
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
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

    @Test
    fun qrLookupNetworkFailureIsNotReportedAsUnknownInvitation() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("agent.jean", "agent123")
        val viewModel = ScannerViewModel(
            FailingInvitationLookupRepository(),
            FakeCheckInRepository(FakeInvitationRepository(FakeTableRepository()), audit),
            auth
        )

        viewModel.loadInvitationForDecision("QR-NETWORK")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.checkInResult is CheckInResult.NetworkError)
        assertFalse(viewModel.uiState.value.checkInResult is CheckInResult.UnknownInvitation)
        assertEquals("Impossible de joindre le serveur HappiGuest.", viewModel.uiState.value.operationError)
        assertFalse(viewModel.uiState.value.isProcessing)
        Dispatchers.resetMain()
    }

    @Test
    fun checkInRetryKeepsItsKeyButChangingPersonsCreatesANewIntentKey() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("agent.jean", "agent123")
        val invitations = FakeInvitationRepository(FakeTableRepository())
        val checkIns = RecordingFailedCheckInRepository(invitations, audit)
        val viewModel = ScannerViewModel(invitations, checkIns, auth)
        viewModel.loadInvitationForDecision(Invitation("inv-1", "QR-1", "Ameno", InvitationType.GROUP, 3))

        viewModel.confirmAdmission { }
        advanceUntilIdle()
        viewModel.confirmAdmission { }
        advanceUntilIdle()
        viewModel.updateCountToAdmit(2)
        viewModel.confirmAdmission { }
        advanceUntilIdle()

        assertEquals(3, checkIns.checkInKeys.size)
        assertEquals(checkIns.checkInKeys[0], checkIns.checkInKeys[1])
        assertNotEquals(checkIns.checkInKeys[1], checkIns.checkInKeys[2])
        Dispatchers.resetMain()
    }

    @Test
    fun refusalRetryKeepsItsKeyButChangingReasonCreatesANewIntentKey() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("agent.jean", "agent123")
        val invitations = FakeInvitationRepository(FakeTableRepository())
        val checkIns = RecordingFailedCheckInRepository(invitations, audit)
        val viewModel = ScannerViewModel(invitations, checkIns, auth)
        viewModel.setPendingQr("QR-REFUSAL")

        viewModel.recordRefusal("Premier motif", {}, {})
        advanceUntilIdle()
        viewModel.recordRefusal("Premier motif", {}, {})
        advanceUntilIdle()
        viewModel.recordRefusal("Motif corrigé", {}, {})
        advanceUntilIdle()

        assertEquals(3, checkIns.refusalKeys.size)
        assertEquals(checkIns.refusalKeys[0], checkIns.refusalKeys[1])
        assertNotEquals(checkIns.refusalKeys[1], checkIns.refusalKeys[2])
        Dispatchers.resetMain()
    }

    @Test
    fun ambiguousCheckInIntentSurvivesViewModelRecreation() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("agent.jean", "agent123")
        val invitations = FakeInvitationRepository(FakeTableRepository())
        val checkIns = RecordingFailedCheckInRepository(invitations, audit)
        val savedState = SavedStateHandle()
        val invitation = Invitation("inv-restore", "QR-RESTORE", "Ameno", InvitationType.SINGLE, 1)

        ScannerViewModel(invitations, checkIns, auth, savedState).also { viewModel ->
            viewModel.loadInvitationForDecision(invitation)
            viewModel.confirmAdmission { }
            advanceUntilIdle()
        }

        ScannerViewModel(invitations, checkIns, auth, savedState).also { viewModel ->
            viewModel.loadInvitationForDecision(invitation)
            viewModel.confirmAdmission { }
            advanceUntilIdle()
        }

        assertEquals(2, checkIns.checkInKeys.size)
        assertEquals(checkIns.checkInKeys[0], checkIns.checkInKeys[1])
        Dispatchers.resetMain()
    }

    @Test
    fun successfulCheckInClearsPersistedAmbiguousIntent() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("agent.jean", "agent123")
        val invitations = FakeInvitationRepository(FakeTableRepository())
        val checkIns = RecordingSuccessfulCheckInRepository(invitations, audit)
        val savedState = SavedStateHandle()
        val invitation = Invitation("inv-clear", "QR-CLEAR", "Ameno", InvitationType.SINGLE, 1)

        ScannerViewModel(invitations, checkIns, auth, savedState).also { viewModel ->
            viewModel.loadInvitationForDecision(invitation)
            viewModel.confirmAdmission { }
            advanceUntilIdle()
        }

        ScannerViewModel(invitations, checkIns, auth, savedState).also { viewModel ->
            viewModel.loadInvitationForDecision(invitation)
            viewModel.confirmAdmission { }
            advanceUntilIdle()
        }

        assertEquals(2, checkIns.checkInKeys.size)
        assertNotEquals(checkIns.checkInKeys[0], checkIns.checkInKeys[1])
        Dispatchers.resetMain()
    }

    @Test
    fun ambiguousRefusalIntentSurvivesViewModelRecreation() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("agent.jean", "agent123")
        val invitations = FakeInvitationRepository(FakeTableRepository())
        val checkIns = RecordingFailedCheckInRepository(invitations, audit)
        val savedState = SavedStateHandle()

        ScannerViewModel(invitations, checkIns, auth, savedState).also { viewModel ->
            viewModel.setPendingQr("QR-REFUSAL-RESTORE")
            viewModel.recordRefusal("Incident", {}, {})
            advanceUntilIdle()
        }

        ScannerViewModel(invitations, checkIns, auth, savedState).also { viewModel ->
            viewModel.setPendingQr("QR-REFUSAL-RESTORE")
            viewModel.recordRefusal("Incident", {}, {})
            advanceUntilIdle()
        }

        assertEquals(2, checkIns.refusalKeys.size)
        assertEquals(checkIns.refusalKeys[0], checkIns.refusalKeys[1])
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

    private class FailingInvitationLookupRepository : InvitationRepository by FakeInvitationRepository(FakeTableRepository()) {
        override suspend fun findByQr(qrValue: String): Result<Invitation?> =
            Result.failure(RemoteNetworkException(IllegalStateException("offline")))
    }

    private class RecordingFailedCheckInRepository(
        invitations: com.happiguest.domain.repository.InvitationRepository,
        audit: com.happiguest.domain.repository.AuditRepository,
    ) : CheckInRepository by FakeCheckInRepository(invitations, audit) {
        val checkInKeys = mutableListOf<String>()
        val refusalKeys = mutableListOf<String>()

        override suspend fun performCheckIn(
            qrValue: String,
            countToAdmit: Int,
            agentId: String,
            agentName: String,
            idempotencyKey: String,
            notes: String?,
        ): CheckInResult {
            checkInKeys += idempotencyKey
            return CheckInResult.Error("Ambiguous network outcome")
        }

        override suspend fun recordRefusal(
            qrValue: String,
            reason: String,
            agentId: String,
            agentName: String,
            idempotencyKey: String,
            invitationId: String?,
            invitationName: String?,
        ): Result<CheckIn> {
            refusalKeys += idempotencyKey
            return Result.failure(IllegalStateException("Ambiguous network outcome"))
        }
    }

    private class RecordingSuccessfulCheckInRepository(
        invitations: com.happiguest.domain.repository.InvitationRepository,
        audit: com.happiguest.domain.repository.AuditRepository,
    ) : CheckInRepository by FakeCheckInRepository(invitations, audit) {
        val checkInKeys = mutableListOf<String>()

        override suspend fun performCheckIn(
            qrValue: String,
            countToAdmit: Int,
            agentId: String,
            agentName: String,
            idempotencyKey: String,
            notes: String?,
        ): CheckInResult {
            checkInKeys += idempotencyKey
            return CheckInResult.Success(
                checkIn = CheckIn(
                    id = "check-in-$idempotencyKey",
                    invitationId = "inv-clear",
                    invitationName = "Ameno",
                    countAdmitted = countToAdmit,
                    agentId = agentId,
                    agentName = agentName,
                ),
                updatedInvitation = Invitation(
                    id = "inv-clear",
                    qrValue = qrValue,
                    displayName = "Ameno",
                    type = InvitationType.SINGLE,
                    capacity = countToAdmit,
                    admittedCount = countToAdmit,
                ),
                message = "Check-in confirmé",
            )
        }
    }
}
