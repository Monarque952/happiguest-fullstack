package com.happiguest.backend.platform

import kotlin.test.Test
import kotlin.test.assertTrue

class ApiContractSnapshotTest {
    @Test
    fun `openapi exposes platform context and operational contract`() {
        val openApi =
            javaClass.classLoader
                .getResource("openapi/happiguest.yaml")!!
                .readText()
        listOf(
            "/api/v1/me/events:",
            "/api/v1/organizations:",
            "/api/v1/organizations/{organizationId}/events:",
            "/api/v1/events/{eventId}/archive:",
            "/api/v1/events/{eventId}/memberships:",
            "/api/v1/events/{eventId}/memberships/{membershipId}/revoke:",
            "CreateEventMembershipRequest",
            "Idempotency-Key",
            "X-Request-ID",
            "EVENT_CONTEXT_REQUIRED",
            "assignedGuestsCount",
        ).forEach { requiredFragment ->
            assertTrue(openApi.contains(requiredFragment), "OpenAPI is missing $requiredFragment")
        }
    }
}
