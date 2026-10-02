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
)

private val json = Json { ignoreUnknownKeys = true }

class PublicRsvpRepository {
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
                           COALESCE(s.accessibility_preferences_enabled, FALSE),
                           i.display_name, i.capacity,
                           COALESCE(r.status, 'PENDING'), COALESCE(r.confirmed_guest_ids, '[]'::jsonb),
                           COALESCE(r.preferences, '{}'::jsonb), COALESCE(r.version, 0)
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
                            )
                        PublicInvitationRecord(
                            accessId = rows.getObject(1, UUID::class.java),
                            invitationId = rows.getObject(2, UUID::class.java),
                            eventId = rows.getObject(3, UUID::class.java),
                            eventStatus = rows.getString(4),
                            invitationStatus = rows.getString(5),
                            event = event,
                            displayName = rows.getString(16),
                            capacity = rows.getInt(17),
                            guests = emptyList(),
                            rsvpStatus = rows.getString(18),
                            confirmedGuestIds = decodeList(rows.getString(19)),
                            preferences = decodeMap(rows.getString(20)),
                            version = rows.getInt(21),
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
        return record.copy(guests = guests)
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
                INSERT INTO invitation_rsvp(invitation_id, status, confirmed_guest_ids, preferences, version)
                VALUES (?, ?, ?::jsonb, ?::jsonb, ?)
                ON CONFLICT (invitation_id) DO UPDATE SET status = EXCLUDED.status,
                    confirmed_guest_ids = EXCLUDED.confirmed_guest_ids,
                    preferences = EXCLUDED.preferences,
                    version = EXCLUDED.version,
                    updated_at = CURRENT_TIMESTAMP
                """.trimIndent(),
            ).use {
                it.setObject(1, invitationId)
                it.setString(2, status)
                it.setString(3, guestIdsJson)
                it.setString(4, preferencesJson)
                it.setInt(5, nextVersion)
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
