package com.happiguest.backend.common

import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal

enum class Role { AGENT, SUPERVISOR, ADMIN }

fun ApplicationCall.authenticatedUser(): Pair<String, Role> {
    val principal = principal<JWTPrincipal>() ?: throw ApiException(401, ErrorCode.UNAUTHORIZED, "Authentification requise.")
    val id = principal.payload.subject ?: throw ApiException(401, ErrorCode.UNAUTHORIZED, "Jeton invalide.")
    val role =
        runCatching { Role.valueOf(principal.payload.getClaim("role").asString()) }
            .getOrElse { throw ApiException(401, ErrorCode.UNAUTHORIZED, "Rôle invalide.") }
    return id to role
}

fun ApplicationCall.requireRole(vararg allowed: Role): Pair<String, Role> {
    val user = authenticatedUser()
    if (user.second !in allowed) throw ApiException(403, ErrorCode.FORBIDDEN, "Permissions insuffisantes.")
    return user
}
