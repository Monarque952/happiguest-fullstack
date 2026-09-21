package com.happiguest.feature.invitations

import com.happiguest.domain.model.Guest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuestIdentityTest {
    private fun guest(id: String, name: String) = Guest(id, "inv-1", name)

    @Test
    fun renamingKeepsExistingIdentity() {
        val result = mergeGuestDrafts("inv-1", listOf(guest("id-1", "Marie")), listOf(GuestDraft("id-1", "Maria")))
        assertEquals("id-1", result.single().id)
        assertEquals("Maria", result.single().name)
    }

    @Test
    fun deletingAndReorderingKeepTheRemainingIdentities() {
        val existing = listOf(guest("id-1", "Jean"), guest("id-2", "Marie"), guest("id-3", "Paul"))
        val result = mergeGuestDrafts(
            "inv-1",
            existing,
            listOf(GuestDraft("id-2", "Marie"), GuestDraft("id-3", "Paul"))
        )
        assertEquals(listOf("id-2", "id-3"), result.map { it.id })
    }

    @Test
    fun reorderingDoesNotMoveIdentity() {
        val existing = listOf(guest("id-1", "Jean"), guest("id-2", "Marie"))
        val result = mergeGuestDrafts("inv-1", existing, listOf(GuestDraft("id-2", "Marie"), GuestDraft("id-1", "Jean")))
        assertEquals("id-2", result[0].id)
        assertEquals("id-1", result[1].id)
    }

    @Test
    fun onlyNewGuestHasNoPersistedIdentityBeforeServerCreation() {
        val result = mergeGuestDrafts(
            "inv-1",
            listOf(guest("id-1", "Jean")),
            listOf(GuestDraft("id-1", "Jean"), GuestDraft(name = "Sophie"))
        )
        assertEquals("id-1", result[0].id)
        assertNotEquals("id-1", result[1].id)
        assertTrue(result[1].id.isBlank())
    }
}
