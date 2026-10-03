package com.happiguest

import org.junit.Assert.assertEquals
import org.junit.Test

class ReleaseMetadataTest {
    @Test
    fun androidReleaseMetadataIsVersion112() {
        assertEquals(4, BuildConfig.VERSION_CODE)
        assertEquals("1.1.2", BuildConfig.VERSION_NAME)
    }
}
