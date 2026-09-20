package com.happiguest.backend.common

import com.happiguest.backend.database.DatabaseFactory
import java.util.UUID

data class CurrentUser(
    val id: UUID,
    val username: String,
    val displayName: String,
    val role: Role,
    val mustChangePassword: Boolean,
)

class CurrentUserService(
    private val database: DatabaseFactory,
) {
    fun require(id: UUID): CurrentUser =
        database.transaction {
            prepareStatement("SELECT username, display_name, role, active, must_change_password FROM users WHERE id = ?").use { statement ->
                statement.setObject(1, id)
                statement.executeQuery().use { rows ->
                    if (!rows.next()) {
                        throw ApiException(401, ErrorCode.UNAUTHORIZED, "Session utilisateur invalide.")
                    }
                    if (!rows.getBoolean("active")) {
                        throw ApiException(401, ErrorCode.ACCOUNT_DISABLED, "Compte désactivé.")
                    }
                    val role =
                        runCatching { Role.valueOf(rows.getString("role")) }
                            .getOrElse { throw ApiException(401, ErrorCode.UNAUTHORIZED, "Rôle utilisateur invalide.") }
                    CurrentUser(
                        id,
                        rows.getString("username"),
                        rows.getString("display_name"),
                        role,
                        rows.getBoolean("must_change_password"),
                    )
                }
            }
        }
}
