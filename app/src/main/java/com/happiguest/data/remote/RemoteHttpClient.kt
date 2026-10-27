package com.happiguest.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.takeFrom
import io.ktor.serialization.kotlinx.json.json
import com.happiguest.domain.model.ConnectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

class RemoteHttpClient(
    private val sessionStore: SessionStore,
    private val baseUrl: String = ApiConfig.baseUrl,
    private val httpClient: HttpClient = createClient(baseUrl),
) {
    private val refreshMutex = Mutex()
    private var sessionInvalidationListener: (() -> Unit)? = null
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.SERVER_UNAVAILABLE)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()
    private val _eventContext = MutableStateFlow<String?>(null)
    val eventContext: StateFlow<String?> = _eventContext.asStateFlow()

    fun setEventContext(eventId: String?) {
        _eventContext.value = eventId
    }

    fun setSessionInvalidationListener(listener: () -> Unit) {
        sessionInvalidationListener = listener
    }

    suspend inline fun <reified T> get(path: String, query: Map<String, String> = emptyMap()): T =
        execute(HttpMethod.Get, path, query = query)

    suspend inline fun <reified T> post(
        path: String,
        body: Any? = null,
        idempotencyKey: String? = null,
    ): T = execute(HttpMethod.Post, path, body, idempotencyKey = idempotencyKey)

    suspend inline fun <reified T> patch(path: String, body: Any? = null): T =
        execute(HttpMethod.Patch, path, body)

    suspend inline fun <reified T> delete(path: String): T = execute(HttpMethod.Delete, path)

    suspend inline fun <reified T> unauthenticatedPost(path: String, body: Any? = null): T =
        execute(HttpMethod.Post, path, body, skipAuth = true, allowRefresh = false)

    suspend fun unauthenticatedPostNoContent(path: String, body: Any? = null) {
        val response = requestInternal(
            HttpMethod.Post,
            path,
            body,
            emptyMap(),
            null,
            skipAuth = true,
            allowRefresh = false,
            requestId = UUID.randomUUID().toString(),
        )
        if (response.status.value !in 200..299) {
            val error = response.toApiException()
            updateConnectionStateFor(error)
            throw error
        }
        markConnected()
    }

    suspend inline fun <reified T> unauthenticatedGet(path: String): T =
        execute(HttpMethod.Get, path, skipAuth = true, allowRefresh = false)

    suspend inline fun <reified T> execute(
        method: HttpMethod,
        path: String,
        body: Any? = null,
        query: Map<String, String> = emptyMap(),
        idempotencyKey: String? = null,
        skipAuth: Boolean = false,
        allowRefresh: Boolean = true,
    ): T {
        val response = requestInternal(
            method,
            path,
            body,
            query,
            idempotencyKey,
            skipAuth,
            allowRefresh,
            requestId = UUID.randomUUID().toString(),
        )
        if (response.status.value !in 200..299) {
            val error = response.toApiException()
            updateConnectionStateFor(error)
            if (!skipAuth && isDefinitiveAuthenticationCode(error.code)) {
                notifySessionInvalidated()
            }
            throw error
        }
        markConnected()
        return runCatchingCancellable { response.body<T>() }.getOrElse {
            markServerUnavailable()
            throw RemoteNetworkException(it)
        }
    }

    @PublishedApi
    internal suspend fun requestInternal(
        method: HttpMethod,
        path: String,
        body: Any?,
        query: Map<String, String>,
        idempotencyKey: String?,
        skipAuth: Boolean,
        allowRefresh: Boolean,
        requestId: String,
    ): io.ktor.client.statement.HttpResponse {
        val response = runCatchingCancellable {
            httpClient.request {
                this.method = method
                url {
                    takeFrom(baseUrlFor(path))
                    query.forEach { (key, value) -> parameters.append(key, value) }
                }
                configureHeaders(skipAuth, idempotencyKey, requestId, path)
                if (body != null) {
                    contentType(ContentType.Application.Json)
                    setBody(body)
                }
            }
        }.getOrElse {
            markServerUnavailable()
            throw RemoteNetworkException(it)
        }

        val failedAccessToken = if (!skipAuth) sessionStore.loadSession()?.accessToken else null
        if (response.status.value == 401 && allowRefresh && !skipAuth && refresh(failedAccessToken)) {
            return requestInternal(
                method,
                path,
                body,
                query,
                idempotencyKey,
                skipAuth = false,
                allowRefresh = false,
                requestId = requestId,
            )
        }
        return response
    }

    @PublishedApi
    internal fun updateConnectionStateFor(error: RemoteApiException) {
        if (error.code in definitiveAuthenticationCodes) {
            _connectionState.value = ConnectionState.AUTHENTICATION_REQUIRED
        } else if (error.statusCode in 500..599) {
            _connectionState.value = ConnectionState.SERVER_UNAVAILABLE
        }
    }

    @PublishedApi
    internal fun markConnected() {
        _connectionState.value = ConnectionState.CONNECTED
    }

    @PublishedApi
    internal fun markServerUnavailable() {
        _connectionState.value = ConnectionState.SERVER_UNAVAILABLE
    }

    @PublishedApi
    internal fun notifySessionInvalidated() {
        sessionInvalidationListener?.invoke()
    }

    @PublishedApi
    internal fun isDefinitiveAuthenticationCode(code: String): Boolean = code in definitiveAuthenticationCodes

    private suspend fun refresh(failedAccessToken: String?): Boolean = refreshMutex.withLock {
        val current = sessionStore.loadSession() ?: return false
        if (failedAccessToken != null && current.accessToken != failedAccessToken) {
            return true
        }
        val response = runCatchingCancellable {
            httpClient.request {
                method = HttpMethod.Post
                url { takeFrom(baseUrlFor("api/v1/auth/refresh")) }
                header("X-Request-ID", UUID.randomUUID().toString())
                contentType(ContentType.Application.Json)
                setBody(RefreshRequestDto(current.refreshToken))
            }
        }.getOrElse {
            _connectionState.value = ConnectionState.SERVER_UNAVAILABLE
            throw RemoteNetworkException(it)
        }
        if (response.status.value in 200..299) {
            _connectionState.value = ConnectionState.CONNECTED
        } else if (response.status.value in 500..599) {
            _connectionState.value = ConnectionState.SERVER_UNAVAILABLE
        }
        if (response.status.value !in 200..299) {
            if (response.status.value in 500..599 || response.status == io.ktor.http.HttpStatusCode.TooManyRequests) {
                _connectionState.value = ConnectionState.SERVER_UNAVAILABLE
                throw RemoteNetworkException(IllegalStateException("Refresh HTTP ${response.status.value}"))
            }
            val error = response.toApiException()
            if (error.code in setOf("UNAUTHORIZED", "ACCOUNT_DISABLED", "INVALID_CREDENTIALS")) {
                sessionStore.clearSession()
                sessionInvalidationListener?.invoke()
                _connectionState.value = ConnectionState.AUTHENTICATION_REQUIRED
            }
            return false
        }
        val refreshed = runCatchingCancellable { response.body<AuthResponseDto>() }
            .getOrElse {
                markServerUnavailable()
                throw RemoteNetworkException(it)
            }
        sessionStore.saveSession(
            SessionTokens(refreshed.accessToken, refreshed.refreshToken, refreshed.accessTokenExpiresAt),
        )
        true
    }

    private fun HttpRequestBuilder.configureHeaders(
        skipAuth: Boolean,
        idempotencyKey: String?,
        requestId: String,
        path: String,
    ) {
        header("X-Request-ID", requestId)
        if (!skipAuth) {
            sessionStore.loadSession()?.accessToken?.let { header(HttpHeaders.Authorization, "Bearer $it") }
        }
        idempotencyKey?.let { header("Idempotency-Key", it) }
        if (!skipAuth && path.isEventScoped()) {
            _eventContext.value?.let { header("X-Event-ID", it) }
        }
    }

    private fun String.isEventScoped(): Boolean =
        startsWith("api/v1/") &&
            !startsWith("api/v1/auth/") &&
            this != "api/v1/me/events"

    private fun baseUrlFor(path: String): String = baseUrl.trimEnd('/') + "/" + path.trimStart('/')

    @PublishedApi
    internal suspend fun io.ktor.client.statement.HttpResponse.toApiException(): RemoteApiException {
        val error = runCatchingCancellable { body<ErrorEnvelopeDto>().error }.getOrNull()
        val fallbackCode = when (status.value) {
            401 -> "UNAUTHORIZED"
            403 -> "FORBIDDEN"
            404 -> "NOT_FOUND"
            429 -> "RATE_LIMITED"
            else -> "INTERNAL_ERROR"
        }
        return RemoteApiException(
            code = error?.code ?: fallbackCode,
            statusCode = status.value,
            message = error?.message ?: "Erreur API HappiGuest (" + status.value + ").",
            requestId = error?.requestId,
        )
    }

    companion object {
        private val definitiveAuthenticationCodes = setOf("UNAUTHORIZED", "ACCOUNT_DISABLED", "INVALID_CREDENTIALS")
        fun createClient(baseUrl: String): HttpClient = HttpClient(Android) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true; explicitNulls = false })
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 20_000
                connectTimeoutMillis = 10_000
                socketTimeoutMillis = 20_000
            }
        }
    }
}
