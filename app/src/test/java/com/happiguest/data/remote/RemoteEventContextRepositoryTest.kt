package com.happiguest.data.remote

import com.happiguest.domain.model.AppSettings
import com.happiguest.domain.repository.SettingsRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteEventContextRepositoryTest {
    @Test
    fun `refresh keeps a stored active event selected`() = runTest {
        val settings = MemorySettings(selectedEventId = "event-2")
        val repository = RemoteEventContextRepository(client(settings) {
            respondJson("""
                [
                  {"id":"membership-1","eventId":"event-1","eventName":"Event 1","organizationId":"org-1","role":"CHECKIN_AGENT","status":"ACTIVE"},
                  {"id":"membership-2","eventId":"event-2","eventName":"Event 2","organizationId":"org-1","role":"CHECKIN_AGENT","status":"ACTIVE"}
                ]
            """.trimIndent())
        }, settings)

        repository.refresh().getOrThrow()

        assertEquals("event-2", repository.observeSelectedEventId().valueForTest())
    }

    @Test
    fun `select rejects revoked membership and preserves previous event`() = runTest {
        val settings = MemorySettings(selectedEventId = "event-1")
        val repository = RemoteEventContextRepository(client(settings) {
            respondJson("""
                [
                  {"id":"membership-1","eventId":"event-1","eventName":"Event 1","organizationId":"org-1","role":"CHECKIN_AGENT","status":"ACTIVE"},
                  {"id":"membership-2","eventId":"event-2","eventName":"Event 2","organizationId":"org-1","role":"CHECKIN_AGENT","status":"REVOKED"}
                ]
            """.trimIndent())
        }, settings)
        repository.refresh().getOrThrow()

        val result = repository.selectEvent("event-2")

        assertTrue(result.isFailure)
        assertEquals("event-1", repository.observeSelectedEventId().valueForTest())
    }

    @Test
    fun `refresh ignores an active membership attached to an archived event`() = runTest {
        val settings = MemorySettings(selectedEventId = "event-2")
        val repository = RemoteEventContextRepository(client(settings) {
            respondJson("""
                [
                  {"id":"membership-1","eventId":"event-1","eventName":"Event 1","organizationId":"org-1","role":"CHECKIN_AGENT","status":"ACTIVE","eventStatus":"ACTIVE","operational":true},
                  {"id":"membership-2","eventId":"event-2","eventName":"Event 2","organizationId":"org-1","role":"CHECKIN_AGENT","status":"ACTIVE","eventStatus":"ARCHIVED","operational":false}
                ]
            """.trimIndent())
        }, settings)

        repository.refresh().getOrThrow()

        assertEquals("event-1", repository.observeSelectedEventId().valueForTest())
    }

    private fun client(
        settings: MemorySettings,
        handler: suspend io.ktor.client.engine.mock.MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ) = RemoteHttpClient(
        sessionStore = object : SessionStore {
            override fun saveSession(tokens: SessionTokens) = Unit
            override fun loadSession(): SessionTokens? = SessionTokens("access", "refresh", "2099-01-01T00:00:00Z")
            override fun clearSession() = Unit
            override fun saveCachedUser(user: com.happiguest.domain.model.User) = Unit
            override fun loadCachedUser(): com.happiguest.domain.model.User? = null
        },
        baseUrl = "https://example.test/",
        httpClient = HttpClient(MockEngine(handler)) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        },
    )

    private fun io.ktor.client.engine.mock.MockRequestHandleScope.respondJson(body: String) = respond(
        content = body,
        status = HttpStatusCode.OK,
        headers = Headers.build { append("Content-Type", ContentType.Application.Json.toString()) },
    )

    private class MemorySettings(selectedEventId: String?) : SettingsRepository {
        private val state = MutableStateFlow(AppSettings())
        var selectedEventId: String? = selectedEventId

        override fun observeSettings(): Flow<AppSettings> = state.asStateFlow()
        override suspend fun getSettings(): AppSettings = state.value
        override suspend fun updateVibration(enabled: Boolean) = Unit
        override suspend fun updateSound(enabled: Boolean) = Unit
        override suspend fun updateAutoReturnToScanner(enabled: Boolean) = Unit
        override suspend fun getSelectedEventId(): String? = selectedEventId
        override suspend fun setSelectedEventId(eventId: String?) { selectedEventId = eventId }
    }

    private suspend fun <T> Flow<T>.valueForTest(): T {
        var value: T? = null
        this@valueForTest.first { candidate -> value = candidate; true }
        return requireNotNull(value)
    }
}
