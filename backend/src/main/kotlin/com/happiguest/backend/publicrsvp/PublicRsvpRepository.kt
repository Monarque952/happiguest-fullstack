package com.happiguest.backend.publicrsvp

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.sql.Connection
import java.sql.ResultSet
import java.time.OffsetDateTime
import java.util.UUID

data class InvitationAccessRecord(
    val accessId: UUID,
    val invitationId: UUID,
    val eventId: UUID,
    val tokenHash: String,
)

data class PublicInvitationRecord(
    val accessId: UUID,
    val invitationId: UUID,
    val eventId: UUID,
    val eventStatus: String,
    val invitationStatus: String,
    val event: PublicEventView,
    val displayName: String,
    val capacity: Int,
    val guests: List<PublicGuest>,
    val rsvpStatus: String,
    val confirmedGuestIds: List<String>,
    val preferences: Map<String, String>,
    val version: Int,
    val sessions: List<PublicSessionView> = emptyList(),
)

private val json = Json { ignoreUnknownKeys = true }

class PublicRsvpRepository {
    fun allowResolve(
        connection: Connection,
        key: String,
        maxRequests: Int = 30,
        windowSeconds: Long = 60,
    ): Boolean {
        val now = java.time.Instant.now()
        connection.prepareStatement("INSERT INTO public_rsvp_rate_limits(rate_key, window_started_at, request_count) VALUES (?, ?, 0) ON CONFLICT (rate_key) DO NOTHING").use {
            it.setString(1, key)
            it.setTimestamp(2, java.sql.Timestamp.from(now))
            it.executeUpdate()
        }
        return connection.prepareStatement("SELECT window_started_at, request_count FROM public_rsvp_rate_limits WHERE rate_key = ? FOR UPDATE").use { statement ->
            statement.setString(1, key)
            statement.executeQuery().use { rows ->
                if (!rows.next()) return@use false
                val startedAt = rows.getTimestamp(1).toInstant()
                val count = rows.getInt(2)
                if (now.epochSecond - startedAt.epochSecond >= windowSeconds) {
                    updateResolveRate(connection, key, now, 1)
                    true
                } else if (count >= maxRequests) {
                    false
                } else {
                    updateResolveRate(connection, key, startedAt, count + 1)
                    true
                }
            }
        }
    }

    private fun updateResolveRate(
        connection: Connection,
        key: String,
        startedAt: java.time.Instant,
        count: Int,
    ) {
        connection.prepareStatement("UPDATE public_rsvp_rate_limits SET window_started_at = ?, request_count = ?, updated_at = CURRENT_TIMESTAMP WHERE rate_key = ?").use {
            it.setTimestamp(1, java.sql.Timestamp.from(startedAt))
            it.setInt(2, count)
            it.setString(3, key)
            it.executeUpdate()
        }
    }

    fun readSettings(
        connection: Connection,
        eventId: UUID,
    ): PublicEventSettingsView? =
        connection
            .prepareStatement(
                "SELECT event_id, public_title, public_description, venue, practical_information, rsvp_deadline, dietary_preferences_enabled, accessibility_preferences_enabled, rsvp_policy, consent_required, consent_version FROM event_public_settings WHERE event_id = ?",
            ).use { statement ->
                statement.setObject(1, eventId)
                statement.executeQuery().use { rows ->
                    if (!rows.next()) null else settings(rows)
                }
            }

    fun upsertSettings(
        connection: Connection,
        eventId: UUID,
        body: PublicEventSettingsRequest,
    ): PublicEventSettingsView {
        connection
            .prepareStatement(
                """
                INSERT INTO event_public_settings(event_id, public_title, public_description, venue, practical_information, rsvp_deadline, dietary_preferences_enabled, accessibility_preferences_enabled, rsvp_policy, consent_required, consent_version)
                VALUES (?, ?, ?, ?, ?, ?::timestamptz, ?, ?, ?, ?, ?)
                ON CONFLICT (event_id) DO UPDATE SET public_title = EXCLUDED.public_title,
                    public_description = EXCLUDED.public_description, venue = EXCLUDED.venue,
                    practical_information = EXCLUDED.practical_information, rsvp_deadline = EXCLUDED.rsvp_deadline,
                    dietary_preferences_enabled = EXCLUDED.dietary_preferences_enabled,
                    accessibility_preferences_enabled = EXCLUDED.accessibility_preferences_enabled,
                    rsvp_policy = EXCLUDED.rsvp_policy,
                    consent_required = EXCLUDED.consent_required,
                    consent_version = EXCLUDED.consent_version,
                    updated_at = CURRENT_TIMESTAMP
                """.trimIndent(),
            ).use {
                it.setObject(1, eventId)
                it.setString(2, body.publicTitle)
                it.setString(3, body.publicDescription)
                it.setString(4, body.venue)
                it.setString(5, body.practicalInformation)
                it.setString(6, body.rsvpDeadline)
                it.setBoolean(7, body.dietaryPreferencesEnabled)
                it.setBoolean(8, body.accessibilityPreferencesEnabled)
                it.setString(9, body.rsvpPolicy)
                it.setBoolean(10, body.consentRequired)
                it.setString(11, body.consentVersion)
                it.executeUpdate()
            }
        return readSettings(connection, eventId)!!
    }

    fun invitationBelongsToEvent(
        connection: Connection,
        invitationId: UUID,
        eventId: UUID,
    ): Boolean =
        connection.prepareStatement("SELECT 1 FROM invitations WHERE id = ? AND event_id = ?").use {
            it.setObject(1, invitationId)
            it.setObject(2, eventId)
            it.executeQuery().use { rows -> rows.next() }
        }

    fun invitationIsAvailable(
        connection: Connection,
        invitationId: UUID,
        eventId: UUID,
    ): Boolean =
        connection.prepareStatement("SELECT status FROM invitations WHERE id = ? AND event_id = ?").use {
            it.setObject(1, invitationId)
            it.setObject(2, eventId)
            it.executeQuery().use { rows -> rows.next() && rows.getString(1) !in setOf("BLOCKED", "CANCELLED") }
        }

    fun rsvpSummary(
        connection: Connection,
        eventId: UUID,
    ): PublicRsvpSummary =
        connection
            .prepareStatement(
                """
                SELECT COUNT(i.id), COUNT(*) FILTER (WHERE COALESCE(r.status, 'PENDING') = 'PENDING'),
                       COUNT(*) FILTER (WHERE r.status = 'ACCEPTED'), COUNT(*) FILTER (WHERE r.status = 'DECLINED'),
                       COALESCE(SUM(CASE WHEN r.status = 'ACCEPTED' THEN jsonb_array_length(r.confirmed_guest_ids) ELSE 0 END), 0)
                FROM invitations i LEFT JOIN invitation_rsvp r ON r.invitation_id = i.id
                WHERE i.event_id = ?
                """.trimIndent(),
            ).use { statement ->
                statement.setObject(1, eventId)
                statement.executeQuery().use { rows ->
                    rows.next()
                    PublicRsvpSummary(rows.getInt(1), rows.getInt(2), rows.getInt(3), rows.getInt(4), rows.getInt(5))
                }
            }

    fun accessByToken(
        connection: Connection,
        rawToken: String,
    ): InvitationAccessRecord? =
        connection
            .prepareStatement(
                """
                SELECT a.access_id, a.invitation_id, i.event_id, a.token_hash
                FROM invitation_access_tokens a
                JOIN invitations i ON i.id = a.invitation_id
                WHERE a.token_hash = ? AND a.revoked_at IS NULL
                """.trimIndent(),
            ).use { statement ->
                statement.setString(1, InvitationAccessToken.hash(rawToken))
                statement.executeQuery().use { rows ->
                    if (!rows.next()) null else accessRecord(rows)
                }
            }

    fun accessById(
        connection: Connection,
        accessId: UUID,
    ): InvitationAccessRecord? =
        connection
            .prepareStatement(
                """
                SELECT a.access_id, a.invitation_id, i.event_id, a.token_hash
                FROM invitation_access_tokens a
                JOIN invitations i ON i.id = a.invitation_id
                WHERE a.access_id = ? AND a.revoked_at IS NULL
                """.trimIndent(),
            ).use { statement ->
                statement.setObject(1, accessId)
                statement.executeQuery().use { rows ->
                    if (!rows.next()) null else accessRecord(rows)
                }
            }

    fun markUsed(
        connection: Connection,
        accessId: UUID,
    ) {
        connection.prepareStatement("UPDATE invitation_access_tokens SET last_used_at = CURRENT_TIMESTAMP WHERE access_id = ?").use {
            it.setObject(1, accessId)
            it.executeUpdate()
        }
    }

    fun loadInvitation(
        connection: Connection,
        accessId: UUID,
    ): PublicInvitationRecord? {
        val record =
            connection
                .prepareStatement(
                    """
                    SELECT a.access_id, i.id, i.event_id, e.status, i.status,
                           e.name, e.starts_at, e.ends_at,
                           s.public_title, s.public_description, s.venue, s.practical_information,
                           s.rsvp_deadline, COALESCE(s.dietary_preferences_enabled, FALSE),
                           COALESCE(s.accessibility_preferences_enabled, FALSE), COALESCE(s.rsvp_policy, 'OPTIONAL'),
                           COALESCE(s.consent_required, FALSE), s.consent_version,
                           i.display_name, i.capacity,
                           COALESCE(r.status, 'PENDING'), COALESCE(r.confirmed_guest_ids, '[]'::jsonb),
                           COALESCE(r.preferences, '{}'::jsonb), COALESCE(r.version, 0),
                           COALESCE(r.consent_given, FALSE), r.consent_version
                    FROM invitation_access_tokens a
                    JOIN invitations i ON i.id = a.invitation_id
                    JOIN events e ON e.id = i.event_id
                    LEFT JOIN event_public_settings s ON s.event_id = e.id
                    LEFT JOIN invitation_rsvp r ON r.invitation_id = i.id
                    WHERE a.access_id = ? AND a.revoked_at IS NULL
                    """.trimIndent(),
                ).use { statement ->
                    statement.setObject(1, accessId)
                    statement.executeQuery().use { rows ->
                        if (!rows.next()) return null
                        val event =
                            PublicEventView(
                                name = rows.getString(6),
                                title = rows.getString(9),
                                description = rows.getString(10),
                                startsAt = rows.getObject(7, OffsetDateTime::class.java)?.toString(),
                                endsAt = rows.getObject(8, OffsetDateTime::class.java)?.toString(),
                                venue = rows.getString(11),
                                practicalInformation = rows.getString(12),
                                rsvpDeadline = rows.getObject(13, OffsetDateTime::class.java)?.toString(),
                                dietaryPreferencesEnabled = rows.getBoolean(14),
                                accessibilityPreferencesEnabled = rows.getBoolean(15),
                                rsvpPolicy = rows.getString(16),
                                consentRequired = rows.getBoolean(17),
                                consentVersion = rows.getString(18),
                            )
                        PublicInvitationRecord(
                            accessId = rows.getObject(1, UUID::class.java),
                            invitationId = rows.getObject(2, UUID::class.java),
                            eventId = rows.getObject(3, UUID::class.java),
                            eventStatus = rows.getString(4),
                            invitationStatus = rows.getString(5),
                            event = event,
                            displayName = rows.getString(19),
                            capacity = rows.getInt(20),
                            guests = emptyList(),
                            rsvpStatus = rows.getString(21),
                            confirmedGuestIds = decodeList(rows.getString(22)),
                            preferences = decodeMap(rows.getString(23)),
                            version = rows.getInt(24),
                        )
                    }
                }
        val guests =
            connection.prepareStatement("SELECT id, name FROM guests WHERE invitation_id = ? ORDER BY created_at, id").use { statement ->
                statement.setObject(1, record.invitationId)
                statement.executeQuery().use { rows ->
                    buildList {
                        while (rows.next()) add(PublicGuest(rows.getObject(1, UUID::class.java).toString(), rows.getString(2)))
                    }
                }
            }
        val sessions =
            connection
                .prepareStatement(
                    """
                    SELECT DISTINCT s.id, s.name, s.starts_at, s.ends_at, s.status,
                                    v.name, v.address_line, v.city
                    FROM access_entitlements ae
                    JOIN access_entitlement_sessions aes ON aes.entitlement_id = ae.id
                    JOIN event_sessions s ON s.id = aes.session_id AND s.event_id = ae.event_id
                    LEFT JOIN event_venues v ON v.id = s.venue_id
                    WHERE ae.invitation_id = ? AND ae.event_id = ? AND ae.status = 'ACTIVE'
                    ORDER BY s.starts_at, s.id
                    """.trimIndent(),
                ).use { statement ->
                    statement.setObject(1, record.invitationId)
                    statement.setObject(2, record.eventId)
                    statement.executeQuery().use { rows ->
                        buildList {
                            while (rows.next()) {
                                add(
                                    PublicSessionView(
                                        id = rows.getObject(1, UUID::class.java).toString(),
                                        name = rows.getString(2),
                                        startsAt = rows.getObject(3, OffsetDateTime::class.java).toString(),
                                        endsAt = rows.getObject(4, OffsetDateTime::class.java).toString(),
                                        status = rows.getString(5),
                                        venue = rows.getString(6),
                                        address = rows.getString(7),
                                        city = rows.getString(8),
                                    ),
                                )
                            }
                        }
                    }
                }
        return record.copy(guests = guests, sessions = sessions)
    }

    fun createAccess(
        connection: Connection,
        invitationId: UUID,
    ): GeneratedInvitationAccessTokenWithId {
        connection.prepareStatement("UPDATE invitation_access_tokens SET revoked_at = CURRENT_TIMESTAMP WHERE invitation_id = ? AND revoked_at IS NULL").use {
            it.setObject(1, invitationId)
            it.executeUpdate()
        }
        val generated = InvitationAccessToken.generate()
        val accessId = UUID.randomUUID()
        connection.prepareStatement("INSERT INTO invitation_access_tokens(access_id, invitation_id, token_hash) VALUES (?, ?, ?)").use {
            it.setObject(1, accessId)
            it.setObject(2, invitationId)
            it.setString(3, generated.hash)
            it.executeUpdate()
        }
        return GeneratedInvitationAccessTokenWithId(accessId, generated.raw)
    }

    fun revokeAccess(
        connection: Connection,
        invitationId: UUID,
    ): Boolean =
        connection.prepareStatement("UPDATE invitation_access_tokens SET revoked_at = CURRENT_TIMESTAMP WHERE invitation_id = ? AND revoked_at IS NULL").use {
            it.setObject(1, invitationId)
            it.executeUpdate() > 0
        }

    fun lockInvitation(
        connection: Connection,
        invitationId: UUID,
    ): PublicInvitationRecord? {
        connection.prepareStatement("SELECT id FROM invitations WHERE id = ? FOR UPDATE").use {
            it.setObject(1, invitationId)
            it.executeQuery().use { rows -> if (!rows.next()) return null }
        }
        return accessByInvitation(connection, invitationId)?.let { loadInvitation(connection, it.accessId) }
    }

    fun accessByInvitation(
        connection: Connection,
        invitationId: UUID,
    ): InvitationAccessRecord? =
        connection
            .prepareStatement(
                "SELECT a.access_id, a.invitation_id, i.event_id, a.token_hash FROM invitation_access_tokens a JOIN invitations i ON i.id = a.invitation_id WHERE a.invitation_id = ? AND a.revoked_at IS NULL",
            ).use { statement ->
                statement.setObject(1, invitationId)
                statement.executeQuery().use { rows -> if (!rows.next()) null else accessRecord(rows) }
            }

    fun saveRsvp(
        connection: Connection,
        invitationId: UUID,
        status: String,
        guestIdsJson: String,
        preferencesJson: String,
        expectedVersion: Int?,
        consentAccepted: Boolean,
        consentVersion: String?,
    ): Int {
        val currentVersion =
            connection.prepareStatement("SELECT version FROM invitation_rsvp WHERE invitation_id = ? FOR UPDATE").use { statement ->
                statement.setObject(1, invitationId)
                statement.executeQuery().use { rows -> if (rows.next()) rows.getInt(1) else -1 }
            }
        if (expectedVersion != null && currentVersion >= 0 && expectedVersion != currentVersion) return -1
        val nextVersion = if (currentVersion < 0) 0 else currentVersion + 1
        connection
            .prepareStatement(
                """
                INSERT INTO invitation_rsvp(invitation_id, status, confirmed_guest_ids, preferences, version, consent_given, consent_version, consent_given_at)
                VALUES (?, ?, ?::jsonb, ?::jsonb, ?, ?, ?, CASE WHEN ? THEN CURRENT_TIMESTAMP ELSE NULL END)
                ON CONFLICT (invitation_id) DO UPDATE SET status = EXCLUDED.status,
                    confirmed_guest_ids = EXCLUDED.confirmed_guest_ids,
                    preferences = EXCLUDED.preferences,
                    version = EXCLUDED.version,
                    consent_given = EXCLUDED.consent_given,
                    consent_version = EXCLUDED.consent_version,
                    consent_given_at = CASE WHEN EXCLUDED.consent_given THEN COALESCE(invitation_rsvp.consent_given_at, CURRENT_TIMESTAMP) ELSE invitation_rsvp.consent_given_at END,
                    updated_at = CURRENT_TIMESTAMP
                """.trimIndent(),
            ).use {
                it.setObject(1, invitationId)
                it.setString(2, status)
                it.setString(3, guestIdsJson)
                it.setString(4, preferencesJson)
                it.setInt(5, nextVersion)
                it.setBoolean(6, consentAccepted)
                it.setString(7, consentVersion)
                it.setBoolean(8, consentAccepted)
                it.executeUpdate()
            }
        return nextVersion
    }

    fun findIdempotency(
        connection: Connection,
        accessId: UUID,
        key: String,
    ): IdempotencyRecord? =
        connection.prepareStatement("SELECT request_hash, response_status, response_body::text FROM public_rsvp_idempotency_keys WHERE access_id = ? AND idempotency_key = ? AND expires_at > CURRENT_TIMESTAMP").use {
            it.setObject(1, accessId)
            it.setString(2, key)
            it.executeQuery().use { rows ->
                if (!rows.next()) null else IdempotencyRecord(rows.getString(1), rows.getInt(2), rows.getString(3))
            }
        }

    fun lockIdempotency(
        connection: Connection,
        accessId: UUID,
        key: String,
    ) {
        connection.prepareStatement("SELECT pg_advisory_xact_lock(hashtextextended(?, 0))").use {
            it.setString(1, "$accessId:$key")
            it.executeQuery().use { rows -> rows.next() }
        }
    }

    fun saveIdempotency(
        connection: Connection,
        accessId: UUID,
        key: String,
        requestHash: String,
        status: Int,
        responseBody: String,
    ) {
        connection
            .prepareStatement(
                "INSERT INTO public_rsvp_idempotency_keys(access_id, idempotency_key, request_hash, response_status, response_body, expires_at) VALUES (?, ?, ?, ?, ?::jsonb, CURRENT_TIMESTAMP + INTERVAL '24 hours')",
            ).use {
                it.setObject(1, accessId)
                it.setString(2, key)
                it.setString(3, requestHash)
                it.setInt(4, status)
                it.setString(5, responseBody)
                it.executeUpdate()
            }
    }

    private fun accessRecord(rows: ResultSet) =
        InvitationAccessRecord(
            rows.getObject(1, UUID::class.java),
            rows.getObject(2, UUID::class.java),
            rows.getObject(3, UUID::class.java),
            rows.getString(4),
        )

    private fun settings(rows: ResultSet) =
        PublicEventSettingsView(
            eventId = rows.getObject(1, UUID::class.java).toString(),
            publicTitle = rows.getString(2),
            publicDescription = rows.getString(3),
            venue = rows.getString(4),
            practicalInformation = rows.getString(5),
            rsvpDeadline = rows.getObject(6, OffsetDateTime::class.java)?.toString(),
            dietaryPreferencesEnabled = rows.getBoolean(7),
            accessibilityPreferencesEnabled = rows.getBoolean(8),
            rsvpPolicy = rows.getString(9),
            consentRequired = rows.getBoolean(10),
            consentVersion = rows.getString(11),
        )

    private fun decodeList(value: String): List<String> = runCatching { json.decodeFromString(ListSerializer(String.serializer()), value) }.getOrDefault(emptyList())

    private fun decodeMap(value: String): Map<String, String> = runCatching { json.decodeFromString(MapSerializer(String.serializer(), String.serializer()), value) }.getOrDefault(emptyMap())
}

data class GeneratedInvitationAccessTokenWithId(
    val accessId: UUID,
    val rawToken: String,
)

data class IdempotencyRecord(
    val requestHash: String,
    val responseStatus: Int,
    val responseBody: String,
)

fun encodeGuestIds(values: List<String>): String = Json.encodeToString(ListSerializer(String.serializer()), values)

fun encodePreferences(values: Map<String, String>): String = Json.encodeToString(MapSerializer(String.serializer(), String.serializer()), values)
