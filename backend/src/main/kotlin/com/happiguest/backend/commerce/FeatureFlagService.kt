package com.happiguest.backend.commerce

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.UUID

data class FeatureFlagUpdate(
    val enabled: Boolean,
    val rolloutPercent: Int = if (enabled) 100 else 0,
)

data class FeatureFlagView(
    val flagKey: String,
    val enabled: Boolean,
    val rolloutPercent: Int,
    val updatedAt: String,
)

class FeatureFlagService(
    private val database: DatabaseFactory,
) {
    fun list(
        user: UUID,
        organization: UUID,
    ): List<FeatureFlagView> =
        database.transaction {
            requireOwner(user, organization)
            prepareStatement(
                "SELECT flag_key, enabled, rollout_percent, updated_at FROM organization_feature_flags WHERE organization_id=? ORDER BY flag_key",
            ).use {
                it.setObject(1, organization)
                it.executeQuery().use { rows ->
                    buildList {
                        while (rows.next()) add(read(rows))
                    }
                }
            }
        }

    fun update(
        organization: UUID,
        flagKey: String,
        update: FeatureFlagUpdate,
        actor: UUID,
        requestId: String,
    ) {
        val key = normalizeKey(flagKey)
        if (update.rolloutPercent !in 0..100 || (!update.enabled && update.rolloutPercent != 0)) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Configuration de feature flag invalide.")
        }
        database.transaction {
            prepareStatement(
                """
                INSERT INTO organization_feature_flags(organization_id, flag_key, enabled, rollout_percent, updated_by)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (organization_id, flag_key) DO UPDATE SET
                    enabled=EXCLUDED.enabled,
                    rollout_percent=EXCLUDED.rollout_percent,
                    updated_by=EXCLUDED.updated_by,
                    updated_at=CURRENT_TIMESTAMP
                """.trimIndent(),
            ).use {
                it.setObject(1, organization)
                it.setString(2, key)
                it.setBoolean(3, update.enabled)
                it.setInt(4, update.rolloutPercent)
                it.setObject(5, actor)
                it.executeUpdate()
            }
            prepareStatement(
                "INSERT INTO feature_flag_audit(id, organization_id, flag_key, enabled, rollout_percent, actor_user_id, request_id) VALUES (?, ?, ?, ?, ?, ?, ?)",
            ).use {
                it.setObject(1, UUID.randomUUID())
                it.setObject(2, organization)
                it.setString(3, key)
                it.setBoolean(4, update.enabled)
                it.setInt(5, update.rolloutPercent)
                it.setObject(6, actor)
                it.setString(7, requestId)
                it.executeUpdate()
            }
            writeAudit(
                actor,
                "FEATURE_FLAG_UPDATED",
                "ORGANIZATION",
                organization,
                requestId = requestId,
            )
        }
    }

    fun isEnabled(
        organization: UUID,
        flagKey: String,
        subject: UUID,
    ): Boolean =
        database.transaction {
            val key = normalizeKey(flagKey)
            prepareStatement(
                "SELECT enabled, rollout_percent FROM organization_feature_flags WHERE organization_id=? AND flag_key=?",
            ).use {
                it.setObject(1, organization)
                it.setString(2, key)
                it.executeQuery().use { rows ->
                    if (!rows.next() || !rows.getBoolean("enabled")) return@transaction false
                    val rollout = rows.getInt("rollout_percent")
                    if (rollout >= 100) return@transaction true
                    val digest =
                        MessageDigest
                            .getInstance("SHA-256")
                            .digest("$organization:$key:$subject".toByteArray(StandardCharsets.UTF_8))
                    (digest[0].toInt() and 0xff) % 100 < rollout
                }
            }
        }

    private fun java.sql.Connection.requireOwner(
        user: UUID,
        organization: UUID,
    ) {
        prepareStatement(
            "SELECT 1 FROM organization_owners o JOIN organizations g ON g.id=o.organization_id WHERE o.user_id=? AND o.organization_id=? AND g.status='ACTIVE'",
        ).use {
            it.setObject(1, user)
            it.setObject(2, organization)
            it.executeQuery().use { rows ->
                if (!rows.next()) throw ApiException(403, ErrorCode.FORBIDDEN, "Accès à cette organisation refusé.")
            }
        }
    }

    private fun normalizeKey(value: String): String {
        val key = value.trim().lowercase()
        if (!Regex("[a-z][a-z0-9_.-]{0,79}").matches(key)) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Identifiant de feature flag invalide.")
        }
        return key
    }

    private fun read(rows: java.sql.ResultSet) =
        FeatureFlagView(
            rows.getString("flag_key"),
            rows.getBoolean("enabled"),
            rows.getInt("rollout_percent"),
            rows.getTimestamp("updated_at").toInstant().toString(),
        )
}
