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
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteCheckInRepositoryTest {
    @Test
    fun `cancelled history request escapes repository result instead of becoming an ordinary error`() = runTest {
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(MockEngine { throw CancellationException("history cancelled") }) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            },
        )
        val repository = RemoteCheckInRepository(client, FakeInvitationRepository(FakeTableRepository()))

        val error = runCatching { repository.getCheckIns() }.exceptionOrNull()

        assertTrue(error is CancellationException)
    }

    @Test
    fun `history includes server refusals without exposing raw QR data and sorts newest first`() = runTest {
        val engine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/check-ins" -> respondJson(
                    """[{"id":"check-1","invitationId":"inv-1","persons":2,"agentUserId":"agent-1","createdAt":"2026-09-19T10:00:00Z","invitationName":"Famille A","agentName":"Agent A"}]""",
                )
                "/api/v1/access-refusals" -> respondJson(
                    """[{"id":"refusal-1","invitationId":"inv-2","eventId":"event-1","qrFingerprint":"fingerprint-only","reason":"Invitation déjà utilisée","agentUserId":"agent-2","agentName":"Agent B","createdAt":"2026-09-19T10:05:00Z"}]""",
                )
                else -> error("Unexpected ${request.url.encodedPath}")
            }
        }
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(engine) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        )
        val repository = RemoteCheckInRepository(client, FakeInvitationRepository(FakeTableRepository()))

        val history = repository.getCheckIns().getOrThrow()

        assertEquals(listOf("refusal-1", "check-1"), history.map { it.id })
        assertEquals("Invitation associée", history.first().invitationName)
        assertEquals("Agent B", history.first().agentName)
        assertEquals("Invitation déjà utilisée", history.first().refusalReason)
        assertEquals(com.happiguest.domain.model.CheckInStatus.REFUSED, history.first().status)
        assertNull(history.first().notes)
        assertFalse(history.toString().contains("QR-"))
    }

    @Test
    fun `refusal history fetch is event scoped and follows API pagination`() = runTest {
        val refusalPages = mutableListOf<String?>()
        val fullPage = (1..100).joinToString(",") {
            """{"id":"refusal-$it","reason":"reason","agentUserId":"agent","createdAt":"2026-09-19T10:00:00Z"}"""
        }
        val engine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/check-ins" -> respondJson("[]")
                "/api/v1/access-refusals" -> {
                    refusalPages += request.url.parameters["page"]
                    assertEquals("event-42", request.headers["X-Event-ID"])
                    if (request.url.parameters["page"] == "0") respondJson("[$fullPage]") else respondJson("[]")
                }
                else -> error("Unexpected ${request.url.encodedPath}")
            }
        }
        val client = RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(engine) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        ).apply { setEventContext("event-42") }
        val repository = RemoteCheckInRepository(client, FakeInvitationRepository(FakeTableRepository()))

        val history = repository.getCheckIns().getOrThrow()

        assertEquals(100, history.size)
        assertEquals(listOf("0", "1"), refusalPages)
    }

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
