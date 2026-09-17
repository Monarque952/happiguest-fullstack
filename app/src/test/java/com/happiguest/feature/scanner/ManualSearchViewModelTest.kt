package com.happiguest.feature.scanner

import com.happiguest.data.fake.FakeInvitationRepository
import com.happiguest.data.fake.FakeTableRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ManualSearchViewModelTest {
    @Test
    fun successfulSearchIsExposedByViewModel() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val viewModel = ManualSearchViewModel(FakeInvitationRepository(FakeTableRepository()))
        viewModel.updateQuery("Jean")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.state is ManualSearchState.Success)
        Dispatchers.resetMain()
    }

    @Test
    fun repositoryFailureIsExposedAsErrorAndNotSwallowed() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val viewModel = ManualSearchViewModel(FailingSearchRepository())
        viewModel.updateQuery("Jean")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.state is ManualSearchState.Error)
        Dispatchers.resetMain()
    }

    private class FailingSearchRepository : com.happiguest.domain.repository.InvitationRepository by
        FakeInvitationRepository(FakeTableRepository()) {
        override suspend fun searchInvitations(
            query: String,
            typeFilter: com.happiguest.domain.model.InvitationType?,
            statusFilter: com.happiguest.domain.model.InvitationStatus?
        ): Result<List<com.happiguest.domain.model.Invitation>> =
            Result.failure(IllegalStateException("search failed"))
    }
}
