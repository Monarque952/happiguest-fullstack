package com.happiguest.backend.auth

import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

class LoginRateLimiter(
    private val maxFailures: Int = 10,
    private val windowSeconds: Long = 60,
) {
    private val attempts = ConcurrentHashMap<String, Window>()

    fun check(key: String): Boolean {
        val now = Instant.now().epochSecond
        val current =
            attempts.compute(key) { _, previous ->
                if (previous == null || now - previous.startedAt >= windowSeconds) Window(now, 0) else previous
            } ?: Window(now, 0)
        return current.failures < maxFailures
    }

    fun failure(key: String) {
        attempts.compute(key) { _, previous ->
            val now = Instant.now().epochSecond
            if (previous == null || now - previous.startedAt >= windowSeconds) {
                Window(now, 1)
            } else {
                previous.copy(failures = previous.failures + 1)
            }
        }
    }

    fun success(key: String) {
        attempts.remove(key)
    }

    private data class Window(
        val startedAt: Long,
        val failures: Int,
    )
}
