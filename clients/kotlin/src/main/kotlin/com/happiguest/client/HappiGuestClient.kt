package com.happiguest.client

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.setBody
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.url
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

class HappiGuestApiException(val status: HttpStatusCode, val code: String, override val message: String, val requestId: String? = null) : RuntimeException(message)

class HappiGuestClient(
    private val httpClient: HttpClient,
    baseUrl: String,
) {
    private val baseUrl = baseUrl.trimEnd('/')
    var accessToken: String? = null

    suspend fun login(username: String, password: String, deviceId: String? = null): AuthResponse = post<AuthResponse>("/api/v1/auth/login", LoginRequest(username, password, deviceId), null)
        .also { accessToken = it.accessToken }

    suspend fun refresh(refreshToken: String): AuthResponse = post<AuthResponse>("/api/v1/auth/refresh", RefreshRequest(refreshToken), null)
        .also { accessToken = it.accessToken }

    suspend fun me(): User = get("/api/v1/auth/me")

    suspend fun listInvitations(query: String = "", page: Int = 0, size: Int = 50, eventId: String? = null, requestId: String? = null): Page<Invitation> {
        val response = httpClient.get {
            url("$baseUrl/api/v1/invitations")
            parameter("query", query)
            parameter("page", page)
            parameter("size", size)
            headers(eventId = eventId, requestId = requestId)
        }
        ensureSuccess(response)
        return Page(response.body(), response.pageMetadata())
    }

    suspend fun resolveInvitation(qrValue: String, eventId: String? = null, requestId: String? = null): Invitation = post<Invitation>("/api/v1/invitations/resolve", ResolveQrRequest(qrValue), eventId, requestId)

    suspend fun listTables(eventId: String? = null, requestId: String? = null): List<Table> = get("/api/v1/tables", eventId, requestId)

    suspend fun checkIn(invitationId: String, persons: Int, idempotencyKey: String, eventId: String? = null, requestId: String? = null): CheckInResponse = post<CheckInResponse>("/api/v1/check-ins", CheckInRequest(invitationId, persons), eventId, requestId, idempotencyKey)

    suspend fun recordRefusal(reason: String, idempotencyKey: String, invitationId: String? = null, eventId: String? = null, requestId: String? = null): RefusalResponse = post<RefusalResponse>("/api/v1/access-refusals", RefusalRequest(reason, invitationId), eventId, requestId, idempotencyKey)

    suspend fun listAccessZones(eventId: String, requestId: String? = null): List<AccessZone> = get("/api/v1/events/$eventId/access/zones", eventId, requestId)

    suspend fun resolveAccess(qrContent: String, eventId: String, sessionId: String? = null, gateId: String? = null, requestId: String? = null): AccessDecision =
        post("/api/v1/events/$eventId/access/resolve-qr", AccessResolveRequest(qrContent, sessionId, gateId), eventId, requestId)

    suspend fun accessCheckIn(qrContent: String, persons: Int, idempotencyKey: String, eventId: String, sessionId: String? = null, gateId: String? = null, deviceId: String? = null, requestId: String? = null): CheckInResponse =
        post("/api/v1/events/$eventId/access/check-in", AccessCheckInRequest(qrContent, persons, sessionId, gateId, deviceId, idempotencyKey), eventId, requestId, idempotencyKey)

    suspend fun dashboard(eventId: String? = null, requestId: String? = null): DashboardStatistics = get("/api/v1/statistics/dashboard", eventId, requestId)

    private suspend inline fun <reified T> get(path: String, eventId: String? = null, requestId: String? = null): T {
        val response = httpClient.get { url(baseUrl + path); headers(eventId = eventId, requestId = requestId) }
        ensureSuccess(response)
        return response.body()
    }

    private suspend inline fun <reified T> post(path: String, body: Any, eventId: String?, requestId: String? = null, idempotencyKey: String? = null): T {
        val response = httpClient.post {
            url(baseUrl + path)
            contentType(ContentType.Application.Json)
            headers(eventId, requestId, idempotencyKey)
            setBody(body)
        }
        ensureSuccess(response)
        return response.body()
    }

    private fun io.ktor.client.request.HttpRequestBuilder.headers(eventId: String? = null, requestId: String? = null, idempotencyKey: String? = null) {
        accessToken?.let { header("Authorization", "Bearer $it") }
        eventId?.let { header("X-Event-ID", it) }
        requestId?.let { header("X-Request-ID", it) }
        idempotencyKey?.let { header("Idempotency-Key", it) }
    }

    private suspend fun ensureSuccess(response: HttpResponse) {
        if (response.status.value in 200..299) return
        val error = runCatching { response.body<ApiErrorEnvelope>().error }.getOrNull()
        throw HappiGuestApiException(response.status, error?.code ?: "HTTP_ERROR", error?.message ?: "HTTP ${response.status.value}", error?.requestId)
    }

    private fun HttpResponse.pageMetadata() = PageMetadata(headers["X-Page"]?.toIntOrNull() ?: 0, headers["X-Page-Size"]?.toIntOrNull() ?: 50, headers["X-Has-Next"] == "true")
}
