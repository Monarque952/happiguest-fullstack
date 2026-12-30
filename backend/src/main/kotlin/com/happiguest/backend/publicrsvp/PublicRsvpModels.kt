package com.happiguest.backend.publicrsvp

import kotlinx.serialization.Serializable

@Serializable
data class ResolveInvitationLinkRequest(
    val token: String,
)

@Serializable
data class PublicGuest(
    val id: String,
    val name: String,
)

@Serializable
data class PublicEventView(
    val name: String,
    val title: String? = null,
    val description: String? = null,
    val startsAt: String? = null,
    val endsAt: String? = null,
    val venue: String? = null,
    val practicalInformation: String? = null,
    val rsvpDeadline: String? = null,
    val dietaryPreferencesEnabled: Boolean = false,
    val accessibilityPreferencesEnabled: Boolean = false,
    val rsvpPolicy: String = "OPTIONAL",
    val consentRequired: Boolean = false,
    val consentVersion: String? = null,
    val rsvpClosed: Boolean = false,
)

@Serializable
data class PublicSessionView(
    val id: String,
    val name: String,
    val startsAt: String,
    val endsAt: String,
    val status: String,
    val venue: String? = null,
    val address: String? = null,
    val city: String? = null,
)

@Serializable
data class PublicInvitationView(
    val accessId: String,
    val event: PublicEventView,
    val displayName: String,
    val capacity: Int,
    val guests: List<PublicGuest>,
    val status: String,
    val confirmedGuestIds: List<String> = emptyList(),
    val preferences: Map<String, String> = emptyMap(),
    val sessions: List<PublicSessionView>,
)

@Serializable
data class PublicRsvpRequest(
    val status: String,
    val confirmedGuestIds: List<String> = emptyList(),
    val preferences: Map<String, String> = emptyMap(),
    val expectedVersion: Int? = null,
    val consentAccepted: Boolean = false,
    val consentVersion: String? = null,
)

@Serializable
data class PublicRsvpResponse(
    val accessId: String,
    val status: String,
    val confirmedGuestIds: List<String>,
    val preferences: Map<String, String>,
    val version: Int,
    val consentGiven: Boolean = false,
    val consentVersion: String? = null,
)

@Serializable
data class PublicEventSettingsRequest(
    val publicTitle: String? = null,
    val publicDescription: String? = null,
    val venue: String? = null,
    val practicalInformation: String? = null,
    val rsvpDeadline: String? = null,
    val dietaryPreferencesEnabled: Boolean = false,
    val accessibilityPreferencesEnabled: Boolean = false,
    val rsvpPolicy: String = "OPTIONAL",
    val consentRequired: Boolean = false,
    val consentVersion: String? = null,
)

@Serializable
data class PublicEventSettingsView(
    val eventId: String,
    val publicTitle: String? = null,
    val publicDescription: String? = null,
    val venue: String? = null,
    val practicalInformation: String? = null,
    val rsvpDeadline: String? = null,
    val dietaryPreferencesEnabled: Boolean = false,
    val accessibilityPreferencesEnabled: Boolean = false,
    val rsvpPolicy: String = "OPTIONAL",
    val consentRequired: Boolean = false,
    val consentVersion: String? = null,
)

@Serializable
data class PublicGuestLinkResponse(
    val accessId: String,
    val url: String,
)

@Serializable
data class PublicRsvpSummary(
    val invitationsTotal: Int,
    val pending: Int,
    val accepted: Int,
    val declined: Int,
    val confirmedGuests: Int,
)
