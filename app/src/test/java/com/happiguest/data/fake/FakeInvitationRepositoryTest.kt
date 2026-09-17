package com.happiguest.data.fake

import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationType
import com.happiguest.domain.model.InvitationStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeInvitationRepositoryTest {

    private lateinit var repository: FakeInvitationRepository
    private lateinit var tableRepository: FakeTableRepository

    @Before
    fun setup() {
        runBlocking {
            tableRepository = FakeTableRepository()
            repository = FakeInvitationRepository(tableRepository)
            
            // Reset state before each test
            repository.resetDemoData()
        }
    }

    @Test
    fun testQrUniquenessConstraint() {
        runBlocking {
            // Given an existing QR code
            val existingQr = "I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4" // From DemoData

            // When trying to create a new invitation with the same QR
            val newInv = Invitation(
                id = "",
                qrValue = existingQr,
                displayName = "Test Duplicate",
                type = InvitationType.SINGLE,
                capacity = 1,
                admittedCount = 0,
                tableId = "tbl-1",
                tableName = "Table 1",
                phone = "",
                notes = "",
                status = InvitationStatus.ACTIVE,
                guests = emptyList()
            )
            
            val result = repository.createInvitation(newInv)

            // Then it should fail
            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull()?.message?.contains("déjà attribué") == true)
        }
    }

    @Test
    fun testCaseSensitiveQrConstraint() {
        runBlocking {
            // Given a new invitation with uppercase QR
            val qr = "TOKEN-123"
            val newInv = Invitation(
                id = "test-case-id",
                qrValue = qr,
                displayName = "Case Test",
                type = InvitationType.SINGLE,
                capacity = 1,
                admittedCount = 0,
                tableId = "tbl-1",
                tableName = "Table 1",
                phone = "",
                notes = "",
                status = InvitationStatus.ACTIVE,
                guests = emptyList()
            )
            
            val result = repository.createInvitation(newInv)
            assertTrue(result.isSuccess)
            
            // When searching with different case
            val resultLower = repository.findByQr("token-123").getOrNull()
            val resultExact = repository.findByQr("TOKEN-123").getOrNull()

            // Then only exact match works
            assertTrue(resultLower == null)
            assertTrue(resultExact != null)
        }
    }

    @Test
    fun qrIsStoredExactlyWithoutTrimming() {
        runBlocking {
            val qr = "  Opaque/QR?=Case-Sensitive  "
            val result = repository.createInvitation(
                Invitation("raw-qr", qr, "Raw QR", InvitationType.SINGLE, 1)
            )

            assertTrue(result.isSuccess)
            assertTrue(repository.findByQr(qr).getOrNull() != null)
            assertTrue(repository.findByQr(qr.trim()).getOrNull() == null)
        }
    }

    @Test
    fun updatingInvitationCannotChangeQrOrExistingGuestIds() {
        runBlocking {
            val original = repository.findByQr("I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4").getOrNull()!!
            val existingGuest = original.guests.first()
            val attempted = original.copy(
                qrValue = "MUTATED-QR",
                guests = listOf(existingGuest.copy(name = "Nom modifié"), com.happiguest.domain.model.Guest("new", original.id, "Nouveau"))
            )

            val updated = repository.updateInvitation(attempted).getOrThrow()

            assertEquals(original.qrValue, updated.qrValue)
            assertEquals(existingGuest.id, updated.guests.first().id)
            assertEquals(original.id, updated.guests.first().invitationId)
        }
    }

    @Test
    fun testConcurrentAdmissionDoesNotExceedCapacity() {
        runBlocking {
            // Given an invitation with capacity 2
            val newQr = "CONCURRENT_TEST"
            val newInv = Invitation(
                id = "concurrent-id",
                qrValue = newQr,
                displayName = "Concurrent Test",
                type = InvitationType.COUPLE,
                capacity = 2,
                admittedCount = 0,
                tableId = "tbl-1",
                tableName = "Table 1",
                phone = "",
                notes = "",
                status = InvitationStatus.ACTIVE,
                guests = emptyList()
            )
            
            repository.createInvitation(newInv)
            
            // When multiple check-ins happen concurrently
            val deferreds = (1..10).map {
                async<Result<Invitation>>(Dispatchers.IO) {
                    repository.recordAdmission("concurrent-id", 1)
                }
            }
            deferreds.awaitAll()

            // Then capacity is respected (max 2)
            val finalInv = repository.findByQr(newQr).getOrNull()
            assertEquals(2, finalInv?.admittedCount)
        }
    }
}
