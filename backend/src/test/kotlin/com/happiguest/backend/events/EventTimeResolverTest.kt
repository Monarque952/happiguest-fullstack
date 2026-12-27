package com.happiguest.backend.events

import com.happiguest.backend.common.ApiException
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class EventTimeResolverTest {
    @Test
    fun `event zone determines the instant independently of the device`() {
        assertEquals(
            Instant.parse("2026-10-31T14:00:00Z"),
            EventTimeResolver.resolve(null, "2026-10-31T16:00", "Africa/Lubumbashi", "startsAt"),
        )
    }

    @Test
    fun `ambiguous nonexistent and conflicting times are rejected`() {
        assertFailsWith<ApiException> { EventTimeResolver.resolve(null, "2026-03-29T02:30", "Europe/Paris", "startsAt") }
        assertFailsWith<ApiException> { EventTimeResolver.resolve(null, "2026-10-25T02:30", "Europe/Paris", "startsAt") }
        assertFailsWith<ApiException> { EventTimeResolver.resolve("2026-10-31T14:00:00Z", "2026-10-31T16:00", "UTC", "startsAt") }
    }
}
