package com.happiguest.backend.common

import io.ktor.server.application.ApplicationCall
import io.ktor.server.response.header

data class Pagination(
    val page: Int,
    val size: Int,
) {
    fun hasNext(returnedCount: Int): Boolean = returnedCount == size

    companion object {
        const val DEFAULT_SIZE = 50
        const val MAX_SIZE = 100

        fun from(
            rawPage: String?,
            rawSize: String?,
        ): Pagination {
            val page =
                rawPage?.toIntOrNull()
                    ?: if (rawPage == null) {
                        0
                    } else {
                        throw ApiException(400, ErrorCode.VALIDATION_ERROR, "page doit être un entier positif.")
                    }
            val size =
                rawSize?.toIntOrNull()
                    ?: if (rawSize == null) {
                        DEFAULT_SIZE
                    } else {
                        throw ApiException(400, ErrorCode.VALIDATION_ERROR, "size doit être un entier entre 1 et $MAX_SIZE.")
                    }
            if (page < 0) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "page doit être un entier positif.")
            if (size !in 1..MAX_SIZE) throw ApiException(400, ErrorCode.VALIDATION_ERROR, "size doit être un entier entre 1 et $MAX_SIZE.")
            return Pagination(page, size)
        }
    }
}

fun ApplicationCall.respondPaginationHeaders(
    pagination: Pagination,
    returnedCount: Int,
) {
    response.header("X-Page", pagination.page.toString())
    response.header("X-Page-Size", pagination.size.toString())
    response.header("X-Has-Next", pagination.hasNext(returnedCount).toString())
}
