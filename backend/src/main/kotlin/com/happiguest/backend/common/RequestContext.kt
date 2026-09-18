package com.happiguest.backend.common

import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.header
import io.ktor.server.response.header
import java.util.UUID

fun ApplicationCall.requestId(): String = request.header("X-Request-ID")?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()

fun ApplicationCall.withRequestId(id: String) {
    response.header("X-Request-ID", id)
}
