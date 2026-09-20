package com.happiguest.backend.common

import com.happiguest.backend.database.DatabaseFactory
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.util.AttributeKey
import java.util.UUID

enum class Role { AGENT, SUPERVISOR, ADMIN }

private val currentUserKey = AttributeKey<CurrentUser>("happiguest.current-user")

fun ApplicationCall.currentUser(database: DatabaseFactory): CurrentUser {
    attributes.getOrNull(currentUserKey)?.let { return it }
    val principal = principal<JWTPrincipal>() ?: throw ApiException(401, ErrorCode.UNAUTHORIZED, "Authentification requise.")
    val id =
        runCatching { UUID.fromString(principal.payload.subject ?: "") }
            .getOrElse { throw ApiException(401, ErrorCode.UNAUTHORIZED, "Jeton invalide.") }
    return CurrentUserService(database).require(id).also { attributes.put(currentUserKey, it) }
}

fun ApplicationCall.requireRole(
    database: DatabaseFactory,
    vararg allowed: Role,
): Pair<String, Role> {
    val user = currentUser(database)
    if (user.mustChangePassword) {
        throw ApiException(403, ErrorCode.PASSWORD_CHANGE_REQUIRED, "Le changement de mot de passe est obligatoire avant toute autre action.")
    }
    if (user.role !in allowed) throw ApiException(403, ErrorCode.FORBIDDEN, "Permissions insuffisantes.")
    return user.id.toString() to user.role
}
