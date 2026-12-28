package com.happiguest.backend.commerce

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.UUID

data class PawaPaySettings(
    val enabled: Boolean,
    val baseUrl: String,
    val apiToken: String?,
    val callbackUrl: String?,
    val publicKeysUrl: String,
) {
    companion object {
        fun fromEnvironment(env: Map<String, String> = System.getenv()): PawaPaySettings {
            val environment = env["PAWAPAY_ENVIRONMENT"]?.lowercase() ?: "sandbox"
            require(environment == "sandbox" || environment == "production") { "PAWAPAY_ENVIRONMENT must be sandbox or production" }
            val defaultBase = if (environment == "production") "https://api.pawapay.io" else "https://api.sandbox.pawapay.io"
            val enabled = env["PAWAPAY_ENABLED"]?.toBooleanStrictOrNull() ?: false
            val token = env["PAWAPAY_API_TOKEN"]?.takeIf(String::isNotBlank)
            if (enabled) require(token != null) { "PAWAPAY_API_TOKEN is required when PawaPay is enabled" }
            return PawaPaySettings(
                enabled = enabled,
                baseUrl = (env["PAWAPAY_API_BASE_URL"] ?: defaultBase).trimEnd('/'),
                apiToken = token,
                callbackUrl = env["PAWAPAY_CALLBACK_URL"]?.takeIf(String::isNotBlank),
                publicKeysUrl = env["PAWAPAY_PUBLIC_KEYS_URL"] ?: "$defaultBase/v2/public-key/http",
            )
        }
    }
}

@Serializable
data class PawaPayAccountDetails(
    val phoneNumber: String,
    val provider: String,
)

@Serializable
data class PawaPayPayer(
    val type: String = "MMO",
    val accountDetails: PawaPayAccountDetails,
)

@Serializable
data class PawaPayDepositRequest(
    val depositId: String,
    val payer: PawaPayPayer,
    val amount: String,
    val currency: String,
    val clientReferenceId: String,
    val customerMessage: String,
)

@Serializable
data class PawaPayFailureReason(
    val failureCode: String? = null,
    val failureMessage: String? = null,
)

@Serializable
data class PawaPayDepositResponse(
    val depositId: String,
    val status: String,
    val created: String? = null,
    val failureReason: PawaPayFailureReason? = null,
)

@Serializable
data class PawaPayDepositCallback(
    val depositId: String,
    val status: String,
    val amount: String,
    val currency: String,
    val country: String? = null,
    val providerTransactionId: String? = null,
    val clientReferenceId: String? = null,
)

@Serializable
data class PawaPayPublicKey(
    val id: String,
    val key: String,
)

class PawaPayClient(
    private val settings: PawaPaySettings,
    private val http: HttpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build(),
    private val json: Json =
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        },
) {
    fun initiateDeposit(
        depositId: UUID,
        phoneNumber: String,
        provider: String,
        amount: String,
        currency: String,
        clientReferenceId: String,
        customerMessage: String,
    ): PawaPayDepositResponse {
        require(settings.enabled && settings.apiToken != null) { "PawaPay is disabled" }
        val body =
            json.encodeToString(
                PawaPayDepositRequest.serializer(),
                PawaPayDepositRequest(
                    depositId.toString(),
                    PawaPayPayer(accountDetails = PawaPayAccountDetails(phoneNumber, provider)),
                    amount,
                    currency,
                    clientReferenceId,
                    customerMessage,
                ),
            )
        return json.decodeFromString(PawaPayDepositResponse.serializer(), request("/v2/deposits", "POST", body))
    }

    fun checkDeposit(depositId: UUID): PawaPayDepositResponse {
        val payload = json.parseToJsonElement(request("/v2/deposits/$depositId", "GET", null))
        val data = payload.jsonObject["data"]
        return if (data == null) {
            json.decodeFromJsonElement(PawaPayDepositResponse.serializer(), payload)
        } else {
            json.decodeFromJsonElement(PawaPayDepositResponse.serializer(), data)
        }
    }

    fun fetchPublicKeys(): Map<String, String> {
        require(settings.enabled && settings.apiToken != null) { "PawaPay is disabled" }
        val request =
            HttpRequest
                .newBuilder(URI.create(settings.publicKeysUrl))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer ${settings.apiToken}")
                .header("Accept", "application/json")
                .GET()
                .build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() !in 200..299) throw IllegalStateException("PawaPay public keys HTTP ${response.statusCode()}")
        return json.decodeFromString<List<PawaPayPublicKey>>(response.body()).associate { it.id to it.key }
    }

    private fun request(
        path: String,
        method: String,
        body: String?,
    ): String {
        val builder =
            HttpRequest
                .newBuilder(URI.create(settings.baseUrl + path))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer ${settings.apiToken}")
                .header("Accept", "application/json")
        val request =
            if (body == null) {
                builder.method(method, HttpRequest.BodyPublishers.noBody()).build()
            } else {
                builder.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body)).build()
            }
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() !in 200..299) throw IllegalStateException("PawaPay HTTP ${response.statusCode()}")
        return response.body()
    }
}
