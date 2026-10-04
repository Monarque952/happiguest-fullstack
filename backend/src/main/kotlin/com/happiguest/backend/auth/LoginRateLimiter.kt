package com.happiguest.backend.auth

import java.sql.Connection
import java.time.Instant

interface LoginRateLimiter {
    fun check(
        connection: Connection,
        key: String,
    ): Boolean

    fun failure(
        connection: Connection,
        key: String,
    )

    fun success(
        connection: Connection,
        key: String,
    )
}

class JdbcLoginRateLimiter(
    private val maxFailures: Int = 10,
    private val windowSeconds: Long = 60,
) : LoginRateLimiter {
    override fun check(
        connection: Connection,
        key: String,
    ): Boolean {
        val normalizedKey = UsernameNormalizer.key(key)
        val now = Instant.now()
        insertOrIgnore(connection, normalizedKey, now)
        val row = findForUpdate(connection, normalizedKey) ?: return true
        if (now.epochSecond - row.startedAt.epochSecond >= windowSeconds) {
            update(connection, normalizedKey, now, 0)
            return true
        }
        return row.failures < maxFailures
    }

    override fun failure(
        connection: Connection,
        key: String,
    ) {
        val normalizedKey = UsernameNormalizer.key(key)
        val now = Instant.now()
        val row = findForUpdate(connection, normalizedKey)
        if (row == null || now.epochSecond - row.startedAt.epochSecond >= windowSeconds) {
            insertOrUpdate(connection, normalizedKey, now, 1)
        } else {
            update(connection, normalizedKey, row.startedAt, row.failures + 1)
        }
    }

    override fun success(
        connection: Connection,
        key: String,
    ) {
        val normalizedKey = UsernameNormalizer.key(key)
        connection.prepareStatement("DELETE FROM login_rate_limits WHERE rate_key = ?").use { statement ->
            statement.setString(1, normalizedKey)
            statement.executeUpdate()
        }
    }

    private fun findForUpdate(
        connection: Connection,
        key: String,
    ): RateLimitRow? =
        connection
            .prepareStatement(
                "SELECT window_started_at, failure_count FROM login_rate_limits WHERE rate_key = ? FOR UPDATE",
            ).use { statement ->
                statement.setString(1, key)
                statement.executeQuery().use { rows ->
                    if (!rows.next()) null else RateLimitRow(rows.getTimestamp("window_started_at").toInstant(), rows.getInt("failure_count"))
                }
            }

    private fun insertOrIgnore(
        connection: Connection,
        key: String,
        startedAt: Instant,
    ) {
        connection
            .prepareStatement(
                "INSERT INTO login_rate_limits(rate_key, window_started_at, failure_count) VALUES (?, ?, 0) ON CONFLICT (rate_key) DO NOTHING",
            ).use { statement ->
                statement.setString(1, key)
                statement.setTimestamp(2, java.sql.Timestamp.from(startedAt))
                statement.executeUpdate()
            }
    }

    private fun insertOrUpdate(
        connection: Connection,
        key: String,
        startedAt: Instant,
        failures: Int,
    ) {
        connection
            .prepareStatement(
                """
                INSERT INTO login_rate_limits(rate_key, window_started_at, failure_count)
                VALUES (?, ?, ?)
                ON CONFLICT (rate_key) DO UPDATE SET
                    window_started_at = EXCLUDED.window_started_at,
                    failure_count = EXCLUDED.failure_count,
                    updated_at = CURRENT_TIMESTAMP
                """.trimIndent(),
            ).use { statement ->
                statement.setString(1, key)
                statement.setTimestamp(2, java.sql.Timestamp.from(startedAt))
                statement.setInt(3, failures)
                statement.executeUpdate()
            }
    }

    private fun update(
        connection: Connection,
        key: String,
        startedAt: Instant,
        failures: Int,
    ) {
        connection
            .prepareStatement(
                "UPDATE login_rate_limits SET window_started_at = ?, failure_count = ?, updated_at = CURRENT_TIMESTAMP WHERE rate_key = ?",
            ).use { statement ->
                statement.setTimestamp(1, java.sql.Timestamp.from(startedAt))
                statement.setInt(2, failures)
                statement.setString(3, key)
                statement.executeUpdate()
            }
    }

    private data class RateLimitRow(
        val startedAt: Instant,
        val failures: Int,
    )
}
