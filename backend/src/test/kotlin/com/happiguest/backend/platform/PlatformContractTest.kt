package com.happiguest.backend.platform

import com.happiguest.backend.events.EventDto
import com.happiguest.backend.events.EventStatus
import com.happiguest.backend.memberships.EventMembershipSummary
import com.happiguest.backend.memberships.MembershipStatus
import com.happiguest.backend.organizations.OrganizationDto
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlatformContractTest {
    private val json = Json { encodeDefaults = true }

    @Test
    fun `event status contract serializes stable values`() {
        val event =
            EventDto(
                id = UUID.randomUUID().toString(),
                organizationId = UUID.randomUUID().toString(),
                name = "Mariage Landry & Winnie",
                status = EventStatus.ACTIVE,
                startsAt = "2026-09-25T16:00:00Z",
                endsAt = "2026-09-26T02:00:00Z",
            )

        val payload = json.encodeToString(EventDto.serializer(), event)
        assertEquals(
            "ACTIVE",
            json
                .parseToJsonElement(payload)
                .jsonObject["status"]
                ?.jsonPrimitive
                ?.content,
        )
        assertTrue(payload.contains("organizationId"))
    }

    @Test
    fun `membership contract preserves event scope and lifecycle status`() {
        val membership =
            EventMembershipSummary(
                id = UUID.randomUUID().toString(),
                eventId = UUID.randomUUID().toString(),
                eventName = "Mariage Landry & Winnie",
                organizationId = UUID.randomUUID().toString(),
                role = "EVENT_OWNER",
                status = MembershipStatus.ACTIVE,
                expiresAt = null,
            )

        val decoded = json.decodeFromString(EventMembershipSummary.serializer(), json.encodeToString(membership))
        assertEquals(membership.eventId, decoded.eventId)
        assertEquals(MembershipStatus.ACTIVE, decoded.status)
    }

    @Test
    fun `organization contract exposes stable identity fields`() {
        val organization =
            OrganizationDto(
                id = UUID.randomUUID().toString(),
                name = "HappiGuest Events",
                slug = "happiguest-events",
            )

        val decoded = json.decodeFromString(OrganizationDto.serializer(), json.encodeToString(organization))
        assertEquals("happiguest-events", decoded.slug)
    }
}
