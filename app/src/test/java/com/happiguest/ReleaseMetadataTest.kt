package com.happiguest

import org.junit.Assert.assertEquals
import org.junit.Test

class ReleaseMetadataTest {
    @Test
    fun androidQualificationMetadataIsVersion114() {
        assertEquals(6, BuildConfig.VERSION_CODE)
        assertEquals("1.1.4", BuildConfig.VERSION_NAME)
    }
}
