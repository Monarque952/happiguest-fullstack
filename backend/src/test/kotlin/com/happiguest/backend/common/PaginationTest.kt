package com.happiguest.backend.common

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PaginationTest {
    @Test
    fun `missing values use stable defaults`() {
        assertEquals(Pagination(page = 0, size = 50), Pagination.from(null, null))
    }

    @Test
    fun `invalid values are rejected instead of silently coerced`() {
        assertFailsWith<ApiException> { Pagination.from("not-a-number", "50") }
        assertFailsWith<ApiException> { Pagination.from("0", "0") }
        assertFailsWith<ApiException> { Pagination.from("0", "101") }
    }

    @Test
    fun `returned page exposes additive metadata`() {
        assertEquals(true, Pagination(page = 2, size = 50).hasNext(returnedCount = 50))
        assertEquals(false, Pagination(page = 2, size = 50).hasNext(returnedCount = 7))
    }
}
