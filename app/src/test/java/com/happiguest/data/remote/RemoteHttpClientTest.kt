package com.happiguest.data.remote

import com.happiguest.domain.model.ConnectionState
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
import org.junit.Assert.assertTrue
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import org.junit.Test

class RemoteHttpClientTest {
    @Test
    fun `cancelled transport request propagates without marking a healthy connection unavailable`() = runTest {
        var shouldCancel = false
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(MockEngine {
                if (shouldCancel) throw CancellationException("request cancelled")
                respond(content = "", status = HttpStatusCode.OK)
            }) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        )
        client.get<Unit>("health")
        shouldCancel = true

        val error = runCatching { client.get<Unit>("health") }.exceptionOrNull()

        assertTrue(error is CancellationException)
        assertEquals(ConnectionState.CONNECTED, client.connectionState.value)
    }

    @Test
    fun `cancelled refresh request propagates and keeps connection state truthful`() = runTest {
        val store = MemorySessionStore().apply {
            saveSession(SessionTokens("expired-access", "refresh-1", "2026-09-18T12:15:00Z"))
        }
        val client = RemoteHttpClient(
            sessionStore = store,
            baseUrl = "https://example.test/",
            httpClient = HttpClient(MockEngine { request ->
                when (request.url.encodedPath) {
                    "/api/v1/auth/refresh" -> throw CancellationException("refresh cancelled")
                    "/health" -> respond(content = "", status = HttpStatusCode.OK)
                    else -> respond(content = "", status = HttpStatusCode.Unauthorized)
                }
            }) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        )
        client.get<Unit>("health")

        val error = withContext(NonCancellable) {
            runCatching { client.get<Unit>("api/v1/auth/me") }.exceptionOrNull()
        }

        assertTrue(error is CancellationException)
        assertEquals(ConnectionState.CONNECTED, client.connectionState.value)
        assertEquals("expired-access", store.loadSession()?.accessToken)
    }

    @Test
    fun `event scoped requests carry the selected event context`() = runTest {
        var receivedEventId: String? = null
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(MockEngine { request ->
                receivedEventId = request.headers["X-Event-ID"]
                respond(content = "[]", status = HttpStatusCode.OK)
            }) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        )

        client.setEventContext("event-42")
        client.get<Unit>("api/v1/invitations")

        assertEquals("event-42", receivedEventId)
    }

    @Test
    fun `event discovery does not carry a stale event context`() = runTest {
        var receivedEventId: String? = "sentinel"
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(MockEngine { request ->
                receivedEventId = request.headers["X-Event-ID"]
                respond(content = "[]", status = HttpStatusCode.OK)
            }) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        )

        client.setEventContext("event-42")
        client.get<Unit>("api/v1/me/events")

        assertEquals(null, receivedEventId)
    }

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

    @Test
    fun `ordinary successful API calls mark the connection as connected`() = runTest {
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(MockEngine {
                respond(content = "", status = HttpStatusCode.OK)
            }) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        )

        client.get<Unit>("health")

        assertEquals(ConnectionState.CONNECTED, client.connectionState.value)
    }

    @Test
    fun `definitive authentication errors require authentication without waiting for refresh`() = runTest {
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(MockEngine {
                respond(
                    content = """{"error":{"code":"ACCOUNT_DISABLED","message":"disabled"}}""",
                    status = HttpStatusCode.Unauthorized,
                    headers = Headers.build { append("Content-Type", ContentType.Application.Json.toString()) },
                )
            }) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        )

        runCatching { client.unauthenticatedGet<Unit>("api/v1/auth/me") }

        assertEquals(ConnectionState.AUTHENTICATION_REQUIRED, client.connectionState.value)
    }

    @Test
    fun `unauthorized request without a session notifies the auth repository`() = runTest {
        var invalidated = false
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(MockEngine {
                respond(
                    content = """{"error":{"code":"UNAUTHORIZED","message":"missing session"}}""",
                    status = HttpStatusCode.Unauthorized,
                    headers = Headers.build { append("Content-Type", ContentType.Application.Json.toString()) },
                )
            }) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        )
        client.setSessionInvalidationListener { invalidated = true }

        runCatching { client.get<Unit>("api/v1/invitations") }

        assertEquals(true, invalidated)
        assertEquals(ConnectionState.AUTHENTICATION_REQUIRED, client.connectionState.value)
    }

    @Test
    fun `transport failures mark the server as unavailable`() = runTest {
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(MockEngine {
                throw IllegalStateException("socket closed")
            }) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        )

        runCatching { client.unauthenticatedGet<Unit>("health") }

        assertEquals(ConnectionState.SERVER_UNAVAILABLE, client.connectionState.value)
    }

    @Test
    fun `concurrent unauthorized requests perform one refresh and retry with the rotated session`() = runTest {
        val protectedCalls = AtomicInteger(0)
        val refreshCalls = AtomicInteger(0)
        val store = MemorySessionStore(CountDownLatch(2)).apply {
            saveSession(SessionTokens("expired-access", "refresh-1", "2026-09-18T12:15:00Z"))
        }
        val engine = MockEngine { request ->
            if (request.url.encodedPath == "/api/v1/auth/refresh") {
                refreshCalls.incrementAndGet()
                respond(
                    content = """{"accessToken":"fresh-access","refreshToken":"refresh-2","accessTokenExpiresAt":"2026-09-18T12:30:00Z","user":{"id":"u-1","username":"agent","displayName":"Agent","role":"AGENT"}}""",
                    status = HttpStatusCode.OK,
                    headers = Headers.build { append("Content-Type", ContentType.Application.Json.toString()) },
                )
            } else if (protectedCalls.incrementAndGet() <= 2) {
                respond(
                    content = """{"error":{"code":"UNAUTHORIZED","message":"expired","requestId":"req-1"}}""",
                    status = HttpStatusCode.Unauthorized,
                    headers = Headers.build { append("Content-Type", ContentType.Application.Json.toString()) },
                )
            } else {
                respond(content = "", status = HttpStatusCode.OK)
            }
        }
        val client = RemoteHttpClient(
            sessionStore = store,
            baseUrl = "https://example.test/",
            httpClient = HttpClient(engine) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            },
        )

        coroutineScope {
            listOf(
                async(Dispatchers.Default) { client.get<Unit>("api/v1/auth/me") },
                async(Dispatchers.Default) { client.get<Unit>("api/v1/auth/me") },
            ).awaitAll()
        }

        assertEquals(1, refreshCalls.get())
        assertEquals(4, protectedCalls.get())
        assertEquals("fresh-access", store.loadSession()?.accessToken)
    }

    @Test
    fun `refresh service failure keeps the session and reports a network error`() = runTest {
        val store = MemorySessionStore().apply {
            saveSession(SessionTokens("expired-access", "refresh-1", "2026-09-18T12:15:00Z"))
        }
        val engine = MockEngine { request ->
            if (request.url.encodedPath == "/api/v1/auth/refresh") {
                respond(content = "", status = HttpStatusCode.ServiceUnavailable)
            } else {
                respond(content = "", status = HttpStatusCode.Unauthorized)
            }
        }
        val client = RemoteHttpClient(
            sessionStore = store,
            baseUrl = "https://example.test/",
            httpClient = HttpClient(engine) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            },
        )

        try {
            client.get<Unit>("api/v1/auth/me")
            throw AssertionError("Expected a transient network failure")
        } catch (error: RemoteNetworkException) {
            assertEquals("expired-access", store.loadSession()?.accessToken)
        }
    }

    @Test
    fun `malformed successful refresh response marks the server as unavailable`() = runTest {
        val store = MemorySessionStore().apply {
            saveSession(SessionTokens("expired-access", "refresh-1", "2026-09-18T12:15:00Z"))
        }
        val engine = MockEngine { request ->
            if (request.url.encodedPath == "/api/v1/auth/refresh") {
                respond(
                    content = "{\"accessToken\":\"missing refresh fields\"}",
                    status = HttpStatusCode.OK,
                    headers = Headers.build { append("Content-Type", ContentType.Application.Json.toString()) },
                )
            } else {
                respond(content = "", status = HttpStatusCode.Unauthorized)
            }
        }
        val client = RemoteHttpClient(
            sessionStore = store,
            baseUrl = "https://example.test/",
            httpClient = HttpClient(engine) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            },
        )

        runCatching { client.get<Unit>("api/v1/auth/me") }

        assertEquals(ConnectionState.SERVER_UNAVAILABLE, client.connectionState.value)
        assertEquals("expired-access", store.loadSession()?.accessToken)
    }

    @Test
    fun `revoked refresh clears the session and notifies the auth repository`() = runTest {
        val store = MemorySessionStore().apply {
            saveSession(SessionTokens("expired-access", "refresh-1", "2026-09-18T12:15:00Z"))
        }
        var invalidated = false
        val engine = MockEngine { request ->
            if (request.url.encodedPath == "/api/v1/auth/refresh") {
                respond(
                    content = """{"error":{"code":"UNAUTHORIZED","message":"revoked"}}""",
                    status = HttpStatusCode.Unauthorized,
                    headers = Headers.build { append("Content-Type", ContentType.Application.Json.toString()) },
                )
            } else {
                respond(content = "", status = HttpStatusCode.Unauthorized)
            }
        }
        val client = RemoteHttpClient(
            sessionStore = store,
            baseUrl = "https://example.test/",
            httpClient = HttpClient(engine) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            },
        )
        client.setSessionInvalidationListener { invalidated = true }

        try {
            client.get<Unit>("api/v1/auth/me")
            throw AssertionError("Expected an authentication failure")
        } catch (error: RemoteApiException) {
            assertEquals(null, store.loadSession())
            assertEquals(true, invalidated)
        }
    }

    private class MemorySessionStore(private val firstLoads: CountDownLatch? = null) : SessionStore {
        private var session: SessionTokens? = null
        private val loadCount = AtomicInteger(0)
        @Synchronized override fun saveSession(tokens: SessionTokens) { session = tokens }
        override fun loadSession(): SessionTokens? {
            if (loadCount.incrementAndGet() <= 2) {
                firstLoads?.countDown()
                check(firstLoads?.await(5, TimeUnit.SECONDS) != false) { "Timed out waiting for concurrent requests" }
            }
            return synchronized(this) { session }
        }
        @Synchronized override fun clearSession() { session = null }
    }
}
