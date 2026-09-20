package com.happiguest.data.remote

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
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteUserRepositoryTest {
    @Test
    fun `admin can create user through users endpoint`() = runTest {
        var requestPath = ""
        val repository = RemoteUserRepository(client { request ->
            requestPath = request.url.encodedPath
            respondJson("""{"id":"user-1","username":"agent.a","displayName":"Agent A","role":"AGENT","active":true}""")
        })

        val created = repository.createUser(
            CreateUserInput("agent.a", "Agent A", "strong-password", UserRoleDto.AGENT),
        ).getOrThrow()

        assertEquals("/api/v1/users", requestPath)
        assertEquals("agent.a", created.username)
        assertEquals(UserRoleDto.AGENT, created.role)
        assertTrue(created.active)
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

    private class MemorySessionStore : SessionStore {
        override fun saveSession(tokens: SessionTokens) = Unit
        override fun loadSession(): SessionTokens? = SessionTokens("access", "refresh", "2026-09-20T12:00:00Z")
        override fun clearSession() = Unit
        override fun saveCachedUser(user: com.happiguest.domain.model.User) = Unit
        override fun loadCachedUser(): com.happiguest.domain.model.User? = null
    }
}
