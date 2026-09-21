package com.happiguest.feature.invitations

import com.happiguest.domain.model.Guest

data class GuestDraft(
    val existingId: String? = null,
    val name: String
)

fun mergeGuestDrafts(
    invitationId: String,
    existingGuests: List<Guest>,
    drafts: List<GuestDraft>
): List<Guest> {
    val existingById = existingGuests.associateBy { it.id }
    return drafts.mapNotNull { draft ->
        val name = draft.name.trim()
        if (name.isBlank()) return@mapNotNull null
        val existing = draft.existingId?.let(existingById::get)
        existing?.copy(invitationId = invitationId, name = name)
            ?: Guest(
                // The backend is the authority for persisted guest UUIDs.
                // A new draft must not invent an API-looking identifier.
                id = "",
                invitationId = invitationId,
                name = name
            )
    }
}
