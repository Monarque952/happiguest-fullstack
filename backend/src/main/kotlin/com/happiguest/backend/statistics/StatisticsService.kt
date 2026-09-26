package com.happiguest.backend.statistics

import com.happiguest.backend.database.DatabaseFactory
import java.util.UUID

class StatisticsService(
    private val database: DatabaseFactory,
) {
    fun dashboard(eventId: UUID? = null): DashboardStatistics =
        database.transaction {
            prepareStatement(
                """
                SELECT COUNT(*) invitations_total, COALESCE(SUM(capacity), 0) people_expected,
                COALESCE(SUM(admitted_count), 0) people_admitted,
                COUNT(*) FILTER (WHERE status = 'ACTIVE') invitations_active,
                COUNT(*) FILTER (WHERE status = 'PARTIALLY_USED') invitations_partially,
                COUNT(*) FILTER (WHERE status = 'USED') invitations_used,
                COUNT(*) FILTER (WHERE status = 'BLOCKED') invitations_blocked,
                COUNT(*) FILTER (WHERE status = 'CANCELLED') invitations_cancelled
                FROM invitations
                WHERE (CAST(? AS UUID) IS NULL OR event_id = CAST(? AS UUID))
                """.trimIndent(),
            ).use { statement ->
                statement.setObject(1, eventId)
                statement.setObject(2, eventId)
                statement.executeQuery().use { rows ->
                    rows.next()
                    val expected = rows.getInt("people_expected")
                    val admitted = rows.getInt("people_admitted")
                    val refused =
                        prepareStatement("SELECT COUNT(*) FROM access_refusals WHERE (CAST(? AS UUID) IS NULL OR event_id = CAST(? AS UUID))").use { refusal ->
                            refusal.setObject(1, eventId)
                            refusal.setObject(2, eventId)
                            refusal.executeQuery().use {
                                it.next()
                                it.getInt(1)
                            }
                        }
                    DashboardStatistics(
                        rows.getInt("invitations_total"),
                        expected,
                        admitted,
                        (expected - admitted).coerceAtLeast(0),
                        rows.getInt("invitations_active"),
                        rows.getInt("invitations_partially"),
                        rows.getInt("invitations_used"),
                        rows.getInt("invitations_blocked"),
                        rows.getInt("invitations_cancelled"),
                        refused,
                    )
                }
            }
        }
}
