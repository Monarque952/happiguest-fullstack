package com.happiguest.data.remote

import com.happiguest.data.fake.FakeInvitationRepository
import com.happiguest.data.fake.FakeTableRepository
import com.happiguest.domain.model.Invitation
import com.happiguest.domain.model.InvitationType
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class RemoteCheckInRepositoryTest {
    @Test
    fun `check-in sends the caller supplied user intent key`() = runTest {
        val keys = mutableListOf<String?>()
        val engine = MockEngine { request ->
            keys += request.headers["Idempotency-Key"]
            when (request.url.encodedPath) {
                "/api/v1/invitations/resolve" -> respondJson(
                    """{"id":"inv-1","qrValue":"QR-1","displayName":"Ameno","type":"COUPLE","capacity":2,"admittedCount":0,"remainingCount":2,"status":"ACTIVE","guests":[]}"""
                )
                "/api/v1/check-ins" -> respondJson(
                    """{"checkInId":"check-1","invitationId":"inv-1","persons":1,"admittedCount":1,"remainingCount":1,"invitationStatus":"PARTIALLY_USED","createdAt":"2026-09-19T10:00:00Z"}"""
                )
                "/api/v1/invitations/inv-1" -> respondJson(
                    """{"id":"inv-1","qrValue":"QR-1","displayName":"Ameno","type":"COUPLE","capacity":2,"admittedCount":1,"remainingCount":1,"status":"PARTIALLY_USED","guests":[]}"""
                )
                else -> error("Unexpected ${request.url.encodedPath}")
            }
        }
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(engine) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        )
        val invitations = FakeInvitationRepository(FakeTableRepository())
        invitations.createInvitation(Invitation("inv-1", "QR-1", "Ameno", InvitationType.COUPLE, 2))
        val repository = RemoteCheckInRepository(client, invitations)

        repository.performCheckIn("QR-1", 1, "agent", "Agent", "intent-k", null)

        assertEquals(listOf<String?>("intent-k"), keys)
    }

    @Test
    fun `refusal sends the caller supplied key and does not create a replacement`() = runTest {
        var receivedKey: String? = null
        val engine = MockEngine { request ->
            receivedKey = request.headers["Idempotency-Key"]
            respondJson("""{"refusalId":"ref-1","createdAt":"2026-09-19T10:00:00Z"}""")
        }
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(engine) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        )
        val invitations = FakeInvitationRepository(FakeTableRepository())
        val repository = RemoteCheckInRepository(client, invitations)

        repository.recordRefusal("QR-1", "Incident", "agent", "Agent", "refusal-k", null, null)

        assertEquals("refusal-k", receivedKey)
        assertNotEquals("", receivedKey)
    }

    @Test
    fun `canonical unified qr uses protected access resolver and check in`() = runTest {
        val paths = mutableListOf<String>()
        val engine = MockEngine { request ->
            paths += request.url.encodedPath
            when (request.url.encodedPath) {
                "/api/v1/events/event-1/access/resolve-qr" -> respondJson("""{"decision":"ADMIT","invitationId":"inv-1","displayName":"Ameno","invitationStatus":"ACTIVE","capacity":2,"admittedCount":0,"remainingCount":2}""")
                "/api/v1/events/event-1/access/check-in" -> respondJson("""{"checkInId":"check-1","invitationId":"inv-1","persons":1,"admittedCount":1,"remainingCount":1,"invitationStatus":"PARTIALLY_USED","createdAt":"2026-09-19T10:00:00Z"}""")
                else -> error("Unexpected ${request.url.encodedPath}")
            }
        }
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(engine) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        )
        client.setEventContext("event-1")
        val repository = RemoteCheckInRepository(client, FakeInvitationRepository(FakeTableRepository()))

        val result = repository.performCheckIn("https://invite.example.test/i/abcdefghijklmnopqrstuvwxyz123456", 1, "agent", "Agent", "uqr-k", null)

        assertEquals(true, result is com.happiguest.domain.model.CheckInResult.Success)
        assertEquals(listOf("/api/v1/events/event-1/access/resolve-qr", "/api/v1/events/event-1/access/check-in"), paths)
    }

    private fun MockRequestHandleScope.respondJson(body: String) = respond(
        content = body,
        status = HttpStatusCode.OK,
        headers = Headers.build { append("Content-Type", ContentType.Application.Json.toString()) },
    )

    private class MemorySessionStore : SessionStore {
        private var session: SessionTokens? = null
        override fun saveSession(tokens: SessionTokens) { session = tokens }
        override fun loadSession(): SessionTokens? = session
        override fun clearSession() { session = null }
    }
}
