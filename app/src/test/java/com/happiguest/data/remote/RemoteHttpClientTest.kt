package com.happiguest.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class RemoteHttpClientTest {
    @Test
    fun `post carries idempotency and request headers`() = runTest {
        var receivedIdempotencyKey: String? = null
        var receivedRequestId: String? = null
        val engine = MockEngine { request ->
            receivedIdempotencyKey = request.headers["Idempotency-Key"]
            receivedRequestId = request.headers["X-Request-ID"]
            respond(
                content = """{"checkInId":"check-1","invitationId":"inv-1","persons":1,"admittedCount":1,"remainingCount":0,"invitationStatus":"USED","createdAt":"2026-09-18T12:00:00Z"}""",
                status = HttpStatusCode.OK,
                headers = Headers.build { append("Content-Type", ContentType.Application.Json.toString()) },
            )
        }
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(engine) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            },
        )

        val response = client.post<CheckInResponseDto>(
            path = "api/v1/check-ins",
            body = CheckInRequestDto("inv-1", 1),
            idempotencyKey = "request-1",
        )

        assertEquals("check-1", response.checkInId)
        assertEquals("request-1", receivedIdempotencyKey)
        assertNotNull(receivedRequestId)
    }

    @Test
    fun `api error preserves business code`() = runTest {
        val engine = MockEngine {
            respond(
                content = """{"error":{"code":"CAPACITY_EXCEEDED","message":"no seats","requestId":"req-1"}}""",
                status = HttpStatusCode.Conflict,
                headers = Headers.build { append("Content-Type", ContentType.Application.Json.toString()) },
            )
        }
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(engine) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            },
        )

        try {
            client.post<Unit>("api/v1/check-ins", CheckInRequestDto("inv-1", 2))
            throw AssertionError("Expected RemoteApiException")
        } catch (error: RemoteApiException) {
            assertEquals("CAPACITY_EXCEEDED", error.code)
            assertEquals("req-1", error.requestId)
        }
    }

    private class MemorySessionStore : SessionStore {
        private var session: SessionTokens? = null
        override fun saveSession(tokens: SessionTokens) { session = tokens }
        override fun loadSession(): SessionTokens? = session
        override fun clearSession() { session = null }
    }
}
