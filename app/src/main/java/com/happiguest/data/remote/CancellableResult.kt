package com.happiguest.data.remote

import kotlinx.coroutines.CancellationException

/** Captures ordinary failures as a Result while preserving structured coroutine cancellation. */
@PublishedApi
internal inline fun <T> runCatchingCancellable(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (error: Throwable) {
    Result.failure(error)
}
