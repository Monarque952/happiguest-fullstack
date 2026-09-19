package com.happiguest.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFailsWith
import org.junit.Test

class ApiConfigTest {
    @Test
    fun `release rejects cleartext api url`() {
        assertFailsWith<IllegalArgumentException> {
            ApiConfig.validateBaseUrl("http://preprod.example.test", isDebug = false)
        }
    }

    @Test
    fun `release keeps an https api url normalized`() {
        assertEquals(
            "https://happiguest.happinesskolwezi.com/",
            ApiConfig.validateBaseUrl("https://happiguest.happinesskolwezi.com", isDebug = false),
        )
    }
}
