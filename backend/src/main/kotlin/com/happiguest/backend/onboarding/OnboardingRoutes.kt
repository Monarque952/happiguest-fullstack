package com.happiguest.backend.onboarding

import com.happiguest.backend.common.requestId
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.Serializable

@Serializable
data class SignupRequest(
    val email: String,
    val organization: String,
)

@Serializable
data class ContactRequest(
    val email: String,
)

@Serializable
data class CompleteChallenge(
    val token: String,
    val password: String,
)

@Serializable
data class AcceptedRequest(
    val message: String = "Si la demande est admissible, un message sera envoye.",
)

fun Route.onboardingRoutes(service: OnboardingService) {
    post("/api/v1/auth/signup") {
        val body = call.receive<SignupRequest>()
        service.requestSignup(body.email, body.organization)
        call.respond(AcceptedRequest())
    }
    post("/api/v1/auth/verify") {
        val body = call.receive<CompleteChallenge>()
        call.respond(mapOf("userId" to service.complete(body.token, body.password, "SIGNUP", call.requestId())))
    }
    post("/api/v1/auth/recovery") {
        service.requestReset(call.receive<ContactRequest>().email)
        call.respond(AcceptedRequest())
    }
    post("/api/v1/auth/reset") {
        val body = call.receive<CompleteChallenge>()
        call.respond(mapOf("userId" to service.complete(body.token, body.password, "RESET", call.requestId())))
    }
}
