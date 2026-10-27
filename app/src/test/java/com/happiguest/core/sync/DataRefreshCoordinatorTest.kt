package com.happiguest.core.sync

import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DataRefreshCoordinatorTest {

    @Test
    fun `refreshes every data source even when one source fails`() = runTest {
        val successfulRefreshes = AtomicInteger(0)
        val coordinator = DataRefreshCoordinator(
            refreshActions = listOf<suspend () -> Result<*>>(
                { Result.failure<Unit>(IllegalStateException("statistics unavailable")) },
                { successfulRefreshes.incrementAndGet(); Result.success(Unit) },
                { successfulRefreshes.incrementAndGet(); Result.success(Unit) },
            ),
        )

        coordinator.refreshOnce()

        assertEquals(2, successfulRefreshes.get())
    }

    @Test
    fun `runs one immediate refresh and repeats at the configured interval`() = runTest {
        val refreshCount = AtomicInteger(0)
        val coordinator = DataRefreshCoordinator(
            refreshActions = listOf<suspend () -> Result<*>> { refreshCount.incrementAndGet(); Result.success(Unit) },
            intervalMillis = 15_000,
        )

        val job = async { coordinator.runWhileActive() }
        advanceTimeBy(1)
        assertEquals(1, refreshCount.get())

        advanceTimeBy(14_999)
        assertEquals(1, refreshCount.get())

        advanceTimeBy(1)
        assertEquals(2, refreshCount.get())
        job.cancel()
    }

    @Test
    fun `background lists refresh less often than foreground data`() = runTest {
        val foregroundCalls = AtomicInteger(0)
        val backgroundCalls = AtomicInteger(0)
        val coordinator = DataRefreshCoordinator(
            refreshActions = listOf<suspend () -> Result<*>> {
                foregroundCalls.incrementAndGet(); Result.success(Unit)
            },
            backgroundRefreshActions = listOf<suspend () -> Result<*>> {
                backgroundCalls.incrementAndGet(); Result.success(Unit)
            },
            intervalMillis = 15_000,
            backgroundIntervalMillis = 60_000,
        )

        val job = async { coordinator.runWhileActive() }
        advanceTimeBy(1)
        assertEquals(1, foregroundCalls.get())
        assertEquals(1, backgroundCalls.get())
        advanceTimeBy(59_999)
        assertEquals(4, foregroundCalls.get())
        assertEquals(1, backgroundCalls.get())
        advanceTimeBy(1)
        assertEquals(5, foregroundCalls.get())
        assertEquals(2, backgroundCalls.get())
        job.cancel()
    }

    @Test
    fun `clears operational caches before the first refresh`() = runTest {
        val order = mutableListOf<String>()
        val coordinator = DataRefreshCoordinator(
            clearActions = listOf<suspend () -> Unit> { order += "clear" },
            refreshActions = listOf<suspend () -> Result<*>> { order += "refresh"; Result.success(Unit) },
        )

        coordinator.refreshForContext()

        assertEquals(listOf("clear", "refresh"), order)
    }
}
