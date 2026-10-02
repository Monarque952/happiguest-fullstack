package com.happiguest

import org.junit.Assert.assertEquals
import org.junit.Test

class ReleaseMetadataTest {
    @Test
    fun androidReleaseMetadataIsVersion110() {
        assertEquals(2, BuildConfig.VERSION_CODE)
        assertEquals("1.1.0", BuildConfig.VERSION_NAME)
    }
}
