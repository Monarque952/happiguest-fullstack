package com.happiguest.client

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class HappiGuestClientTest {
    @Test
    fun `list invitations preserves pagination headers and auth`() = runTest {
        val engine = MockEngine { request ->
            assertEquals("Bearer access", request.headers[HttpHeaders.Authorization])
            assertEquals("event", request.headers["X-Event-ID"])
            assertEquals("request", request.headers["X-Request-ID"])
            respond("[]", HttpStatusCode.OK, headers = io.ktor.http.headersOf("Content-Type" to listOf("application/json"), "X-Page" to listOf("2"), "X-Page-Size" to listOf("50"), "X-Has-Next" to listOf("true")))
        }
        val client = HappiGuestClient(HttpClient(engine) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } }, "https://example.test")
        client.accessToken = "access"
        val page = client.listInvitations(eventId = "event", requestId = "request")
        assertEquals(PageMetadata(2, 50, true), page.metadata)
    }
}
