package com.happiguest.feature.audit

import com.happiguest.data.fake.FakeAuditRepository
import com.happiguest.domain.model.AuditAction
import com.happiguest.domain.model.AuditLog
import com.happiguest.domain.repository.AuditRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AuditViewModelTest {
    @Test
    fun `initialization fetches audit logs before observing the state`() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val repository = CountingAuditRepository()

        val viewModel = AuditViewModel(repository)
        advanceUntilIdle()

        assertEquals(1, repository.fetches)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(null, viewModel.uiState.value.errorMessage)
        Dispatchers.resetMain()
    }

    private class CountingAuditRepository : AuditRepository by FakeAuditRepository() {
        var fetches = 0

        override suspend fun getAuditLogs(): Result<List<AuditLog>> {
            fetches++
            return Result.success(emptyList())
        }

        override suspend fun recordLog(
            userId: String,
            userName: String,
            action: AuditAction,
            invitationId: String?,
            invitationName: String?,
            description: String,
        ): Result<AuditLog> = Result.failure(UnsupportedOperationException())
    }
}
