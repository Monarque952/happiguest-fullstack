package com.happiguest.data.remote

import com.happiguest.domain.model.Guest
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GuestRequestMappingTest {
    @Test
    fun `preserves a server UUID`() {
        val id = UUID.randomUUID().toString()

        assertEquals(id, Guest(id, "inv-1", "Marie").toRequestDto().id)
    }

    @Test
    fun `omits a local placeholder id from API payload`() {
        assertNull(Guest("g-inv-1-local", "inv-1", "Sophie").toRequestDto().id)
    }

    @Test
    fun `omits an empty id from API payload`() {
        assertNull(Guest("", "inv-1", "Sophie").toRequestDto().id)
    }
}
