package com.happiguest.backend.invitations

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class InvitationStateTest {
    @Test
    fun `operational status follows admitted count and capacity`() {
        assertEquals("ACTIVE", operationalStatus(0, 2))
        assertEquals("PARTIALLY_USED", operationalStatus(1, 2))
        assertEquals("USED", operationalStatus(2, 2))
    }

    @Test
    fun `unblock derives operational status`() {
        assertEquals("ACTIVE", statusAfterUnblock("BLOCKED", 0, 2))
        assertEquals("PARTIALLY_USED", statusAfterUnblock("BLOCKED", 1, 2))
        assertEquals("USED", statusAfterUnblock("BLOCKED", 2, 2))
    }

    @Test
    fun `cancelled invitations cannot transition`() {
        assertFailsWith<IllegalStateException> {
            transitionStatus("CANCELLED", InvitationCommand.BLOCK)
        }
        assertFailsWith<IllegalStateException> {
            transitionStatus("CANCELLED", InvitationCommand.UNBLOCK)
        }
    }
}
