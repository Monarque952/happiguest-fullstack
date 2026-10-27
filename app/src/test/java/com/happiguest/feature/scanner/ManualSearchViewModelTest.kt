package com.happiguest.feature.scanner

import com.happiguest.data.fake.FakeInvitationRepository
import com.happiguest.data.fake.FakeTableRepository
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationType
import com.happiguest.domain.repository.InvitationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.runCurrent
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ManualSearchViewModelTest {
    @Test
    fun `search waits for debounce and submits only the latest query`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = RecordingSearchRepository()
        val viewModel = ManualSearchViewModel(repository)
        runCurrent()

        viewModel.updateQuery("Fa")
        advanceTimeBy(200)
        viewModel.updateQuery("Famille")
        advanceTimeBy(299)
        assertTrue(repository.queries.isEmpty())
        advanceTimeBy(1)
        runCurrent()
        advanceUntilIdle()

        assertTrue(repository.queries == listOf("Famille"))
        assertTrue(!repository.loadedFullList)
        assertTrue(repository.limits == listOf(20))
        Dispatchers.resetMain()
    }

    @Test
    fun `blank query loads bounded suggestions rather than full invitations`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = RecordingSearchRepository()
        val viewModel = ManualSearchViewModel(repository)

        advanceTimeBy(300)
        runCurrent()
        advanceUntilIdle()

        assertTrue(repository.queries == listOf(""))
        assertTrue(!repository.loadedFullList)
        assertTrue(repository.limits == listOf(10))
        Dispatchers.resetMain()
    }

    @Test
    fun `manual search loads next page and preserves existing results`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val viewModel = ManualSearchViewModel(PagedSearchRepository())
        runCurrent()
        viewModel.updateQuery("Famille")
        advanceTimeBy(300)
        runCurrent()

        val firstPage = viewModel.uiState.value.state as ManualSearchState.Success
        assertTrue(firstPage.invitations.size == 20 && firstPage.hasMore)
        viewModel.loadMore()
        runCurrent()

        val secondPage = viewModel.uiState.value.state as ManualSearchState.Success
        assertTrue(secondPage.invitations.size == 21 && !secondPage.hasMore)
        Dispatchers.resetMain()
    }

    @Test
    fun successfulSearchIsExposedByViewModel() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val viewModel = ManualSearchViewModel(FakeInvitationRepository(FakeTableRepository()))
        viewModel.updateQuery("Jean")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.state is ManualSearchState.Success)
        Dispatchers.resetMain()
    }

    @Test
    fun repositoryFailureIsExposedAsErrorAndNotSwallowed() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val viewModel = ManualSearchViewModel(FailingSearchRepository())
        viewModel.updateQuery("Jean")
        advanceTimeBy(300)
        runCurrent()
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

        override suspend fun searchInvitationsForCheckIn(
            query: String,
            page: Int,
            limit: Int,
        ): Result<List<com.happiguest.domain.model.Invitation>> = searchInvitations(query)
    }

    private class RecordingSearchRepository(
        private val delegate: com.happiguest.domain.repository.InvitationRepository =
            FakeInvitationRepository(FakeTableRepository()),
    ) : com.happiguest.domain.repository.InvitationRepository by delegate {
        val queries = mutableListOf<String>()
        val limits = mutableListOf<Int>()
        var loadedFullList = false

        override suspend fun getInvitations(): Result<List<com.happiguest.domain.model.Invitation>> {
            loadedFullList = true
            return delegate.getInvitations()
        }

        override suspend fun searchInvitations(
            query: String,
            typeFilter: com.happiguest.domain.model.InvitationType?,
            statusFilter: com.happiguest.domain.model.InvitationStatus?
        ): Result<List<com.happiguest.domain.model.Invitation>> {
            queries += query
            return Result.success(emptyList())
        }

        override suspend fun searchInvitationsForCheckIn(
            query: String,
            page: Int,
            limit: Int,
        ): Result<List<com.happiguest.domain.model.Invitation>> {
            queries += query
            limits += limit
            return Result.success(emptyList())
        }

    }

    private class PagedSearchRepository : InvitationRepository by FakeInvitationRepository(FakeTableRepository()) {
        override suspend fun searchInvitationsForCheckIn(
            query: String,
            page: Int,
            limit: Int,
        ): Result<List<Invitation>> = Result.success(
            if (page == 0) (0 until limit).map {
                Invitation("inv-$it", "qr-$it", "Famille $it", InvitationType.GROUP, 2)
            } else {
                listOf(Invitation("inv-last", "qr-last", "Famille suivante", InvitationType.GROUP, 2))
            },
        )
    }
}
