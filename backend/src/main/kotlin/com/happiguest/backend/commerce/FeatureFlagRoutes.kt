package com.happiguest.backend.commerce

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.common.Role
import com.happiguest.backend.common.currentUser
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import com.happiguest.backend.database.DatabaseFactory
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import kotlinx.serialization.Serializable

@Serializable
data class FeatureFlagRequest(
    val enabled: Boolean,
    val rolloutPercent: Int = if (enabled) 100 else 0,
)

fun Route.featureFlagRoutes(
    service: FeatureFlagService,
    database: DatabaseFactory,
) = authenticate("auth-jwt") {
    get("/api/v1/organizations/{organizationId}/feature-flags") {
        call.respond(
            service.list(
                call.currentUser(database).id,
                parseUuidOrThrow(call.parameters["organizationId"], "organizationId"),
            ),
        )
    }
    put("/api/v1/organizations/{organizationId}/feature-flags/{flagKey}") {
        val actor = call.currentUser(database)
        if (actor.role != Role.ADMIN) {
            throw ApiException(403, ErrorCode.FORBIDDEN, "Accès réservé à l'administration de plateforme.")
        }
        service.update(
            parseUuidOrThrow(call.parameters["organizationId"], "organizationId"),
            call.parameters["flagKey"].orEmpty(),
            call.receive<FeatureFlagRequest>().let { FeatureFlagUpdate(it.enabled, it.rolloutPercent) },
            actor.id,
            call.requestId(),
        )
        call.respond(mapOf("status" to "updated"))
    }
}
