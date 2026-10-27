package com.happiguest.core.sync

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

typealias RefreshAction = suspend () -> Result<*>

/**
 * Keeps the in-memory read models synchronized while the application is in the foreground.
 * Each action owns its error handling so one unavailable endpoint cannot block the others.
 */
class DataRefreshCoordinator(
    private val clearActions: List<suspend () -> Unit> = emptyList(),
    private val refreshActions: List<RefreshAction>,
    private val backgroundRefreshActions: List<RefreshAction> = emptyList(),
    private val intervalMillis: Long = DEFAULT_INTERVAL_MILLIS,
    private val backgroundIntervalMillis: Long = DEFAULT_BACKGROUND_INTERVAL_MILLIS,
) {
    init {
        require(intervalMillis > 0) { "The refresh interval must be positive." }
        require(backgroundIntervalMillis > 0) { "The background refresh interval must be positive." }
    }

    suspend fun refreshOnce() {
        supervisorScope {
            refreshActions.map { action ->
                launch {
                    runCatching { action() }
                        .onFailure { error ->
                            if (error is CancellationException) throw error
                        }
                }
            }.joinAll()
        }
    }

    suspend fun refreshForContext() {
        clearActions.forEach { action -> action() }
        refreshOnce()
        refreshBackgroundOnce()
    }

    suspend fun runWhileActive() {
        clearActions.forEach { action -> action() }
        refreshOnce()
        refreshBackgroundOnce()
        var cyclesSinceBackgroundRefresh = 0
        while (currentCoroutineContext().isActive) {
            delay(intervalMillis)
            refreshOnce()
            cyclesSinceBackgroundRefresh++
            if (cyclesSinceBackgroundRefresh >= backgroundRefreshCycles) {
                refreshBackgroundOnce()
                cyclesSinceBackgroundRefresh = 0
            }
        }
    }

    private suspend fun refreshBackgroundOnce() {
        supervisorScope {
            backgroundRefreshActions.map { action ->
                launch {
                    runCatching { action() }
                        .onFailure { error -> if (error is CancellationException) throw error }
                }
            }.joinAll()
        }
    }

    private val backgroundRefreshCycles: Int
        get() = ((backgroundIntervalMillis + intervalMillis - 1) / intervalMillis).toInt().coerceAtLeast(1)

    private companion object {
        const val DEFAULT_INTERVAL_MILLIS = 15_000L
        const val DEFAULT_BACKGROUND_INTERVAL_MILLIS = 60_000L
    }
}
