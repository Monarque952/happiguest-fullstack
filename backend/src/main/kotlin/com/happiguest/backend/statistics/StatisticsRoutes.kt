package com.happiguest.backend.statistics

import com.happiguest.backend.common.Role
import com.happiguest.backend.common.requireRole
import com.happiguest.backend.common.resolveOperationalEventId
import com.happiguest.backend.database.DatabaseFactory
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route

fun Route.statisticsRoutes(
    service: StatisticsService,
    database: DatabaseFactory,
    legacyEventId: java.util.UUID? = null,
) = authenticate("auth-jwt") {
    route("/api/v1/statistics") {
        get("/dashboard") {
            call.requireRole(database, Role.AGENT, Role.SUPERVISOR, Role.ADMIN)
            call.respond(service.dashboard(call.resolveOperationalEventId(database, legacyEventId)))
        }
    }
}
