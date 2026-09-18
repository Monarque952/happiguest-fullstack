package com.happiguest.backend.common

import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.header
import io.ktor.server.response.header
import io.ktor.util.AttributeKey
import java.util.UUID

private val requestIdKey = AttributeKey<String>("happiguest.request-id")

fun ApplicationCall.requestId(): String {
    attributes.getOrNull(requestIdKey)?.let { return it }
    val supplied =
        request
            .header("X-Request-ID")
            ?.takeIf { it.length in 1..200 && it.none { character -> character == '\r' || character == '\n' } }
    val id = supplied ?: UUID.randomUUID().toString()
    attributes.put(requestIdKey, id)
    response.header("X-Request-ID", id)
    return id
}

fun ApplicationCall.withRequestId(id: String) {
    if (requestId() != id) {
        response.header("X-Request-ID", id)
    }
}
