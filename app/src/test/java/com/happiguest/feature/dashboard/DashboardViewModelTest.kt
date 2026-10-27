package com.happiguest.feature.dashboard

import com.happiguest.data.fake.FakeAuthRepository
import com.happiguest.domain.model.CheckIn
import com.happiguest.domain.model.ConnectionState
import com.happiguest.domain.model.Statistics
import com.happiguest.domain.repository.CheckInRepository
import com.happiguest.domain.repository.StatisticsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runCurrent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {
    @Test
    fun `dashboard remains loading until both parallel requests finish`() = runTest {
        Dispatchers.setMain(kotlinx.coroutines.test.StandardTestDispatcher(testScheduler))
        val statisticsRequest = CompletableDeferred<Result<Statistics>>()
        val statistics = StubStatisticsRepository(Result.success(Statistics()), Statistics(), statisticsRequest)
        val checkIns = StubCheckInRepository(Result.success(emptyList()))
        val viewModel = DashboardViewModel(
            statisticsRepository = statistics,
            checkInRepository = checkIns,
            authRepository = FakeAuthRepository(com.happiguest.data.fake.FakeAuditRepository()),
            connectionState = flowOf(ConnectionState.CONNECTED),
        )

        runCurrent()

        assertTrue(viewModel.uiState.value.isLoading)
        statisticsRequest.complete(Result.success(Statistics()))
        runCurrent()
        assertEquals(false, viewModel.uiState.value.isLoading)
        Dispatchers.resetMain()
    }

    @Test
    fun `one failed dashboard request remains visible when the other request succeeds`() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val cachedStats = Statistics(totalInvitations = 4, expectedGuests = 8)
        val statistics = StubStatisticsRepository(Result.failure(IllegalStateException("stats unavailable")), cachedStats)
        val checkIns = StubCheckInRepository(Result.success(emptyList()))
        val viewModel = DashboardViewModel(
            statisticsRepository = statistics,
            checkInRepository = checkIns,
            authRepository = FakeAuthRepository(com.happiguest.data.fake.FakeAuditRepository()),
            connectionState = flowOf(ConnectionState.SERVER_UNAVAILABLE),
        )

        advanceUntilIdle()

        assertEquals("stats unavailable", viewModel.uiState.value.errorMessage)
        assertEquals(cachedStats, viewModel.uiState.value.statistics)
        assertEquals(false, viewModel.uiState.value.isLoading)
        Dispatchers.resetMain()
    }

    @Test
    fun `retry clears only the recovered dashboard error`() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val statistics = StubStatisticsRepository(Result.failure(IllegalStateException("stats unavailable")), Statistics())
        val checkIns = StubCheckInRepository(Result.failure(IllegalStateException("history unavailable")))
        val viewModel = DashboardViewModel(
            statisticsRepository = statistics,
            checkInRepository = checkIns,
            authRepository = FakeAuthRepository(com.happiguest.data.fake.FakeAuditRepository()),
            connectionState = flowOf(ConnectionState.SERVER_UNAVAILABLE),
        )
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.errorMessage != null)

        statistics.nextResult = Result.success(Statistics(totalInvitations = 1))
        viewModel.retry()
        advanceUntilIdle()

        assertEquals("history unavailable", viewModel.uiState.value.errorMessage)
        Dispatchers.resetMain()
    }

    private class StubStatisticsRepository(
        var nextResult: Result<Statistics>,
        initial: Statistics,
        private val request: CompletableDeferred<Result<Statistics>>? = null,
    ) : StatisticsRepository {
        private val state = MutableStateFlow(initial)

        override fun observeStatistics(): Flow<Statistics> = state

        override suspend fun getStatistics(): Result<Statistics> {
            request?.let { return it.await() }
            nextResult.getOrNull()?.let { statistics -> state.value = statistics }
            return nextResult
        }
    }

    private class StubCheckInRepository(
        private var nextResult: Result<List<CheckIn>>,
    ) : CheckInRepository by com.happiguest.data.fake.FakeCheckInRepository(
        com.happiguest.data.fake.FakeInvitationRepository(com.happiguest.data.fake.FakeTableRepository()),
        com.happiguest.data.fake.FakeAuditRepository(),
    ) {
        private val state = MutableStateFlow(nextResult.getOrDefault(emptyList()))

        override fun observeCheckIns(): Flow<List<CheckIn>> = state

        override suspend fun getCheckIns(): Result<List<CheckIn>> = nextResult
    }
}
