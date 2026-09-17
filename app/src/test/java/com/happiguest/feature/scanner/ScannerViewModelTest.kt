package com.happiguest.feature.scanner

import com.happiguest.data.fake.FakeAuditRepository
import com.happiguest.data.fake.FakeAuthRepository
import com.happiguest.data.fake.FakeCheckInRepository
import com.happiguest.data.fake.FakeInvitationRepository
import com.happiguest.data.fake.FakeTableRepository
import com.happiguest.domain.model.UserRole
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ScannerViewModelTest {
    @Test
    fun agentCannotActivatePreparationMode() = runTest {
        val audit = FakeAuditRepository()
        val auth = FakeAuthRepository(audit)
        auth.login("agent.jean", "agent123")
        val invitations = FakeInvitationRepository(FakeTableRepository())
        val viewModel = ScannerViewModel(invitations, FakeCheckInRepository(invitations, audit), auth)

        viewModel.setScannerMode(ScannerMode.PREPARATION)
        advanceUntilIdle()

        assertEquals(ScannerMode.ACCESS_CONTROL, viewModel.uiState.value.scannerMode)
        assertEquals(UserRole.AGENT, auth.getCurrentUser()!!.role)
    }
}
