package com.happiguest.feature.invitations

import com.happiguest.domain.model.Guest
import java.util.UUID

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
                id = "g-${invitationId}-${UUID.randomUUID()}",
                invitationId = invitationId,
                name = name
            )
    }
}
