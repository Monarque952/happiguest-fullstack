package com.happiguest.data.remote

import com.happiguest.domain.model.User
import com.happiguest.domain.model.UserRole
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class RemoteRepositoriesTest {
    @Test
    fun `auth repository persists the authenticated user from login`() = runTest {
        val store = MemorySessionStore()
        val repository = RemoteAuthRepository(
            client = client { respondJson(authResponseJson()) },
            sessionStore = store,
        )

        val user = repository.login("admin", "password").getOrThrow()

        assertEquals("admin-1", user.id)
        assertEquals(UserRole.ADMIN, repository.getCurrentUser()?.role)
        assertNotNull(store.loadSession())
    }

    @Test
    fun `invitation repository follows pagination beyond one hundred records`() = runTest {
        val pages = mutableListOf<String?>()
        val repository = RemoteInvitationRepository(client { request ->
            pages += request.url.parameters["page"]
            val page = request.url.parameters["page"]?.toInt() ?: 0
            respondJson(invitationPage(if (page == 0) 0 until 100 else 100 until 101))
        })

        val invitations = repository.getInvitations().getOrThrow()

        assertEquals(101, invitations.size)
        assertEquals(listOf("0", "1"), pages)
    }

    @Test
    fun `manual check-in lookup uses one bounded page without replacing the full invitation cache`() = runTest {
        val pages = mutableListOf<String?>()
        val sizes = mutableListOf<String?>()
        val repository = RemoteInvitationRepository(client { request ->
            pages += request.url.parameters["page"]
            sizes += request.url.parameters["size"]
            respondJson(invitationPage(0..2))
        })

        val results = repository.searchInvitationsForCheckIn("Famille", limit = 3).getOrThrow()
        repository.searchInvitationsForCheckIn("Famille", page = 4, limit = 3).getOrThrow()

        assertEquals(3, results.size)
        assertEquals(listOf("0", "4"), pages)
        assertEquals(listOf("3", "3"), sizes)
        assertEquals(emptyList<com.happiguest.domain.model.Invitation>(), repository.observeInvitations().first())
    }

    @Test
    fun `table repository maps the backend table contract`() = runTest {
        val repository = RemoteTableRepository(client {
            respondJson("""[{"id":"table-1","name":"Table 1","capacity":8,"assignedGuestsCount":6}]""")
        })

        val tables = repository.getTables().getOrThrow()

        assertEquals(1, tables.size)
        assertEquals(6, tables.single().assignedGuestsCount)
    }

    @Test
    fun `audit repository maps an audit page`() = runTest {
        val repository = RemoteAuditRepository(client {
            respondJson("""[{"id":"audit-1","action":"CHECKIN_CREATED","createdAt":"2026-09-19T10:00:00Z"}]""")
        })

        val logs = repository.getAuditLogs().getOrThrow()

        assertEquals(1, logs.size)
        assertEquals("audit-1", logs.single().id)
    }

    @Test
    fun `statistics repository maps dashboard values`() = runTest {
        val repository = RemoteStatisticsRepository(client {
            respondJson("""{"invitationsTotal":10,"peopleExpected":20,"peopleAdmitted":8,"peopleRemaining":12,"invitationsActive":4,"invitationsPartiallyUsed":2,"invitationsUsed":3,"invitationsBlocked":1,"invitationsCancelled":0,"refusedAttempts":5}""")
        })

        val statistics = repository.getStatistics().getOrThrow()

        assertEquals(10, statistics.totalInvitations)
        assertEquals(12, statistics.remainingGuests)
    }

    private fun client(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData): RemoteHttpClient =
        RemoteHttpClient(
            sessionStore = MemorySessionStore(),
            baseUrl = "https://example.test/",
            httpClient = HttpClient(MockEngine(handler)) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            },
        )

    private fun MockRequestHandleScope.respondJson(body: String) = respond(
        content = body,
        status = HttpStatusCode.OK,
        headers = Headers.build { append("Content-Type", ContentType.Application.Json.toString()) },
    )

    private fun invitationPage(indices: IntRange): String = indices.joinToString(prefix = "[", postfix = "]") { index ->
        """{"id":"inv-$index","displayName":"Invitation $index","type":"GROUP","capacity":5,"admittedCount":0,"remainingCount":5,"status":"ACTIVE","guests":[]}"""
    }

    private fun authResponseJson() = """{"accessToken":"access","refreshToken":"refresh","accessTokenExpiresAt":"2026-09-19T11:00:00Z","user":{"id":"admin-1","username":"admin","displayName":"Admin","role":"ADMIN"}}"""

    private class MemorySessionStore : SessionStore {
        private var session: SessionTokens? = null
        private var user: User? = null
        override fun saveSession(tokens: SessionTokens) { session = tokens }
        override fun loadSession(): SessionTokens? = session
        override fun clearSession() { session = null; user = null }
        override fun saveCachedUser(user: User) { this.user = user }
        override fun loadCachedUser(): User? = user
    }
}
