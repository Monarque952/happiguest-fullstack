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

    fun invitationAnalytics(eventId: UUID): InvitationAnalytics =
        database.transaction {
            val invitationCounts =
                prepareStatement(
                    """
                    SELECT COUNT(*),
                           COUNT(*) FILTER (WHERE EXISTS (SELECT 1 FROM unified_invitation_credentials u WHERE u.invitation_id=i.id AND u.revoked_at IS NULL)),
                           COUNT(*) FILTER (WHERE EXISTS (SELECT 1 FROM invitation_access_tokens a WHERE a.invitation_id=i.id AND a.token_kind='LEGACY' AND a.revoked_at IS NULL)),
                           COALESCE(SUM(i.admitted_count),0)
                    FROM invitations i WHERE i.event_id=?
                    """.trimIndent(),
                ).use { statement ->
                    statement.setObject(1, eventId)
                    statement.executeQuery().use { rows ->
                        rows.next()
                        IntArray(4) { index -> rows.getInt(index + 1) }
                    }
                }
            val rsvp =
                prepareStatement(
                    """
                    SELECT COUNT(*) FILTER (WHERE COALESCE(r.status,'PENDING')='PENDING'),
                           COUNT(*) FILTER (WHERE r.status='ACCEPTED'),
                           COUNT(*) FILTER (WHERE r.status='DECLINED'),
                           COALESCE(SUM(CASE WHEN r.status='ACCEPTED' THEN jsonb_array_length(r.confirmed_guest_ids) ELSE 0 END),0)
                    FROM invitations i LEFT JOIN invitation_rsvp r ON r.invitation_id=i.id WHERE i.event_id=?
                    """.trimIndent(),
                ).use { statement ->
                    statement.setObject(1, eventId)
                    statement.executeQuery().use { rows ->
                        rows.next()
                        IntArray(4) { index -> rows.getInt(index + 1) }
                    }
                }
            val refused =
                prepareStatement("SELECT COUNT(*) FROM access_refusals WHERE event_id=?").use {
                    it.setObject(1, eventId)
                    it.executeQuery().use { rows ->
                        rows.next()
                        rows.getInt(1)
                    }
                }
            val batches =
                prepareStatement("SELECT COUNT(*) FROM invitation_import_batches WHERE event_id=?").use {
                    it.setObject(1, eventId)
                    it.executeQuery().use { rows ->
                        rows.next()
                        rows.getInt(1)
                    }
                }
            val quota =
                prepareStatement(
                    "SELECT COALESCE(SUM(l.delta),0) FROM entitlement_ledger l JOIN commercial_entitlements e ON e.id=l.entitlement_id JOIN events v ON v.organization_id=e.organization_id WHERE v.id=? AND l.operation_key LIKE 'invitation-import:%'",
                ).use {
                    it.setObject(1, eventId)
                    it.executeQuery().use { rows ->
                        rows.next()
                        rows.getInt(1)
                    }
                }
            InvitationAnalytics(invitationCounts[0], invitationCounts[1], invitationCounts[2], rsvp[0], rsvp[1], rsvp[2], rsvp[3], invitationCounts[3], refused, batches, quota)
        }
}
