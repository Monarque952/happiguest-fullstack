package com.happiguest.backend.fairscale

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FairScaleStatusPolicyTest {
    @Test
    fun `repeated event is safe and a later state can advance`() {
        assertTrue(FairScaleStatusPolicy.shouldApply("PROCESSING", "PROCESSING"))
        assertTrue(FairScaleStatusPolicy.shouldApply("PROCESSING", "SUCCEEDED"))
    }

    @Test
    fun `late earlier event cannot regress a terminal state`() {
        assertFalse(FairScaleStatusPolicy.shouldApply("SUCCEEDED", "PROCESSING"))
        assertFalse(FairScaleStatusPolicy.shouldApply("REFUNDED", "SUCCEEDED"))
    }
}
