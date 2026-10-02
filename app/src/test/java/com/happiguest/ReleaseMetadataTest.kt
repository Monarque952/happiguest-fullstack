package com.happiguest

import org.junit.Assert.assertEquals
import org.junit.Test

class ReleaseMetadataTest {
    @Test
    fun androidReleaseMetadataIsVersion111() {
        assertEquals(3, BuildConfig.VERSION_CODE)
        assertEquals("1.1.1", BuildConfig.VERSION_NAME)
    }
}
