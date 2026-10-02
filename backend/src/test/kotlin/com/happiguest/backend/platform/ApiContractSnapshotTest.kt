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
            "/api/v1/auth/change-password:",
            "CreateEventMembershipRequest",
            "Idempotency-Key",
            "X-Request-ID",
            "X-Event-ID",
            "X-Page",
            "X-Has-Next",
            "happiguest.happinesskolwezi.com",
            "EVENT_CONTEXT_REQUIRED",
            "PASSWORD_CHANGE_REQUIRED",
            "DATABASE_UNAVAILABLE",
            "assignedGuestsCount",
            "/api/v1/public/invitation-links/resolve:",
            "/api/v1/public/invitations/{accessId}/rsvp:",
            "PublicInvitationView",
            "PublicRsvpRequest",
            "INVITATION_LINK_NOT_FOUND",
            "/api/v1/events/{eventId}/public-settings:",
            "/api/v1/events/{eventId}/rsvp-summary:",
            "/api/v1/events/{eventId}/invitations/{invitationId}/guest-link:",
            "PublicGuestLinkResponse",
            "PublicRsvpSummary",
        ).forEach { requiredFragment ->
            assertTrue(openApi.contains(requiredFragment), "OpenAPI is missing $requiredFragment")
        }
    }
}
