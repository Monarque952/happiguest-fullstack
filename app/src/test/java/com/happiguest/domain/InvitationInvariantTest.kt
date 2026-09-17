package com.happiguest.domain

import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.InvitationType
import org.junit.Assert.assertEquals
import org.junit.Test

class InvitationInvariantTest {
    @Test
    fun singleCapacityAndStatuses() {
        val invitation = Invitation("single", "SINGLE", "Single", InvitationType.SINGLE, 1)
        assertEquals(1, invitation.remainingCount)
        assertEquals(InvitationStatus.ACTIVE, invitation.computedStatus)
        assertEquals(InvitationStatus.USED, invitation.copy(admittedCount = 1).computedStatus)
    }

    @Test
    fun coupleCapacityTransitions() {
        val invitation = Invitation("couple", "COUPLE", "Couple", InvitationType.COUPLE, 2)
        assertEquals(2, invitation.remainingCount)
        assertEquals(InvitationStatus.PARTIALLY_USED, invitation.copy(admittedCount = 1).computedStatus)
        assertEquals(1, invitation.copy(admittedCount = 1).remainingCount)
        assertEquals(InvitationStatus.USED, invitation.copy(admittedCount = 2).computedStatus)
    }

    @Test
    fun groupCapacityTransitions() {
        val invitation = Invitation("group", "GROUP", "Group", InvitationType.GROUP, 5)
        assertEquals(5, invitation.remainingCount)
        assertEquals(2, invitation.copy(admittedCount = 3).remainingCount)
        assertEquals(InvitationStatus.PARTIALLY_USED, invitation.copy(admittedCount = 3).computedStatus)
        assertEquals(0, invitation.copy(admittedCount = 5).remainingCount)
        assertEquals(InvitationStatus.USED, invitation.copy(admittedCount = 5).computedStatus)
    }

    @Test
    fun blockedAndCancelledOverrideUsageStatus() {
        val invitation = Invitation("special", "SPECIAL", "Special", InvitationType.SINGLE, 1, admittedCount = 1)
        assertEquals(InvitationStatus.BLOCKED, invitation.copy(status = InvitationStatus.BLOCKED).computedStatus)
        assertEquals(InvitationStatus.CANCELLED, invitation.copy(status = InvitationStatus.CANCELLED).computedStatus)
    }
}
