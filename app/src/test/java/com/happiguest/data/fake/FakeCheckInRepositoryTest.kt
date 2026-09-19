package com.happiguest.data.fake

import com.happiguest.domain.model.CheckInResult
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationStatus
import com.happiguest.domain.model.InvitationType
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeCheckInRepositoryTest {
    @Test
    fun cancelledInvitationCannotBeAdmitted() = runBlocking {
        val tables = FakeTableRepository()
        val invitations = FakeInvitationRepository(tables)
        val audit = FakeAuditRepository()
        val checkIns = FakeCheckInRepository(invitations, audit)
        val created = invitations.createInvitation(Invitation("cancel-me", "CANCEL-ME", "Cancel", InvitationType.SINGLE, 1)).getOrThrow()
        invitations.updateStatus(created.id, InvitationStatus.CANCELLED, "cancelled for test")

        val result = checkIns.performCheckIn("CANCEL-ME", 1, "admin", "Admin", "cancel-intent")

        assertTrue(result is CheckInResult.Cancelled)
        assertEquals(0, invitations.getInvitationById(created.id).getOrThrow().admittedCount)
    }

    @Test
    fun reverseKeepsHistoryAndRestoresCapacity() = runBlocking {
        val tables = FakeTableRepository()
        val invitations = FakeInvitationRepository(tables)
        val audit = FakeAuditRepository()
        val checkIns = FakeCheckInRepository(invitations, audit)
        val created = invitations.createInvitation(Invitation("reverse-me", "REVERSE-ME", "Reverse", InvitationType.SINGLE, 1)).getOrThrow()
        val accepted = checkIns.performCheckIn("REVERSE-ME", 1, "admin", "Admin", "reverse-intent") as CheckInResult.Success

        val reversed = checkIns.reverseCheckIn(accepted.checkIn.id, "Erreur de contrôle", "admin", "Admin").getOrThrow()

        assertEquals(com.happiguest.domain.model.CheckInStatus.REVERSED, reversed.status)
        assertEquals(0, invitations.getInvitationById(created.id).getOrThrow().admittedCount)
        assertTrue(checkIns.getCheckInsByInvitation(created.id).getOrThrow().any { it.id == accepted.checkIn.id })
        assertTrue(audit.getAuditLogs().getOrThrow().any { it.action.name == "CHECKIN_REVERSED" })
    }

    @Test
    fun twoConcurrentCheckInsOnSingleCapacityCannotProduceTwoOfOne() = runBlocking {
        val tables = FakeTableRepository()
        val invitations = FakeInvitationRepository(tables)
        val checkIns = FakeCheckInRepository(invitations, FakeAuditRepository())
        invitations.createInvitation(Invitation("one-only", "ONE-ONLY", "One", InvitationType.SINGLE, 1))

        val results = (1..2).map {
            async(Dispatchers.Default) { checkIns.performCheckIn("ONE-ONLY", 1, "agent", "Agent", "concurrent-$it") }
        }.awaitAll()

        assertEquals(1, results.count { it is CheckInResult.Success })
        assertEquals(1, invitations.findByQr("ONE-ONLY").getOrThrow()!!.admittedCount)
    }

    @Test
    fun usedBlockedUnknownAndCapacityExceededProduceExplicitResults() = runBlocking {
        val tables = FakeTableRepository()
        val invitations = FakeInvitationRepository(tables)
        val checkIns = FakeCheckInRepository(invitations, FakeAuditRepository())
        val used = invitations.createInvitation(Invitation("used", "USED", "Used", InvitationType.SINGLE, 1)).getOrThrow()
        checkIns.performCheckIn("USED", 1, "agent", "Agent", "used-1")
        assertTrue(checkIns.performCheckIn("USED", 1, "agent", "Agent", "used-2") is CheckInResult.AlreadyUsed)

        val limited = invitations.createInvitation(Invitation("limited", "LIMITED", "Limited", InvitationType.COUPLE, 2)).getOrThrow()
        assertTrue(checkIns.performCheckIn("LIMITED", 3, "agent", "Agent", "limited-1") is CheckInResult.CapacityExceeded)
        invitations.updateStatus(limited.id, InvitationStatus.BLOCKED, "blocked for test")
        assertTrue(checkIns.performCheckIn("LIMITED", 1, "agent", "Agent", "limited-2") is CheckInResult.Blocked)
        assertTrue(checkIns.performCheckIn("UNKNOWN", 1, "agent", "Agent", "unknown-1") is CheckInResult.UnknownInvitation)
    }
}
