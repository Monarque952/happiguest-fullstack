package com.happiguest

import org.junit.Assert.assertEquals
import org.junit.Test

class ReleaseMetadataTest {
    @Test
    fun androidReleaseMetadataIsVersion113() {
        assertEquals(5, BuildConfig.VERSION_CODE)
        assertEquals("1.1.3", BuildConfig.VERSION_NAME)
    }
}
