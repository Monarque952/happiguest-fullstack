package com.happiguest.backend.statistics

import com.happiguest.backend.common.Role
import com.happiguest.backend.common.requireRole
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route

fun Route.statisticsRoutes(service: StatisticsService) =
    authenticate("auth-jwt") {
        route("/api/v1/statistics") {
            get("/dashboard") {
                call.requireRole(Role.SUPERVISOR, Role.ADMIN)
                call.respond(service.dashboard())
            }
        }
    }
