package com.happiguest.backend.users

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.auth.PasswordHasher
import com.happiguest.backend.auth.UsernameNormalizer
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.util.UUID

class UserService(
    private val database: DatabaseFactory,
    private val hasher: PasswordHasher = PasswordHasher(),
) {
    fun get(id: UUID): UserDto = database.transaction { get(id) ?: throw ApiException(404, ErrorCode.NOT_FOUND, "Utilisateur introuvable.") }

    fun list(): List<UserDto> =
        database.transaction {
            val users = mutableListOf<UserDto>()
            prepareStatement("SELECT id, username, display_name, role, active, must_change_password FROM users ORDER BY username").use {
                it.executeQuery().use { rows ->
                    while (rows.next()) {
                        users +=
                            read(rows)
                    }
                }
            }
            users
        }

    fun create(
        body: CreateUserRequest,
        actor: UUID,
        requestId: String,
    ): UserDto =
        database.transaction {
            val username = UsernameNormalizer.stored(body.username)
            validate(username, body.displayName, body.password, body.role)
            val id = UUID.randomUUID()
            try {
                prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role, must_change_password) VALUES (?, ?, ?, ?, ?, TRUE)").use {
                    it.setObject(1, id)
                    it.setString(2, username)
                    it.setString(3, body.displayName)
                    it.setString(4, hasher.hash(body.password))
                    it.setString(5, body.role)
                    it.executeUpdate()
                }
            } catch (_: java.sql.SQLException) {
                throw ApiException(409, ErrorCode.CONFLICT, "Le nom utilisateur existe déjà.")
            }
            writeAudit(actor, "USER_CREATED", "USER", id, requestId = requestId)
            get(id)!!
        }

    fun update(
        id: UUID,
        body: UpdateUserRequest,
        actor: UUID,
        requestId: String,
    ): UserDto =
        database.transaction {
            if (body.displayName.isBlank() ||
                body.role !in roles
            ) {
                throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Données utilisateur invalides.")
            }
            ensure(id)
            prepareStatement("UPDATE users SET display_name = ?, role = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setString(1, body.displayName)
                it.setString(2, body.role)
                it.setObject(3, id)
                it.executeUpdate()
            }
            writeAudit(actor, "USER_UPDATED", "USER", id, requestId = requestId)
            get(id)!!
        }

    fun setActive(
        id: UUID,
        active: Boolean,
        actor: UUID,
        requestId: String,
    ): UserDto =
        database.transaction {
            ensure(id)
            prepareStatement("UPDATE users SET active = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setBoolean(1, active)
                it.setObject(2, id)
                it.executeUpdate()
            }
            if (!active) {
                prepareStatement("UPDATE refresh_tokens SET revoked_at = CURRENT_TIMESTAMP WHERE user_id = ? AND revoked_at IS NULL").use {
                    it.setObject(1, id)
                    it.executeUpdate()
                }
            }
            writeAudit(actor, if (active) "USER_ENABLED" else "USER_DISABLED", "USER", id, requestId = requestId)
            get(id)!!
        }

    fun resetPassword(
        id: UUID,
        password: String,
        actor: UUID,
        requestId: String,
    ): UserDto =
        database.transaction {
            ensure(id)
            if (password.length <
                10
            ) {
                throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Le mot de passe doit contenir au moins 10 caractères.")
            }
            prepareStatement("UPDATE users SET password_hash = ?, must_change_password = TRUE, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setString(1, hasher.hash(password))
                it.setObject(2, id)
                it.executeUpdate()
            }
            prepareStatement("UPDATE refresh_tokens SET revoked_at = CURRENT_TIMESTAMP WHERE user_id = ? AND revoked_at IS NULL").use {
                it.setObject(1, id)
                it.executeUpdate()
            }
            writeAudit(actor, "USER_UPDATED", "USER", id, "{\"passwordReset\":true}", requestId)
            get(id)!!
        }

    private fun java.sql.Connection.get(id: UUID): UserDto? =
        prepareStatement("SELECT id, username, display_name, role, active, must_change_password FROM users WHERE id = ?").use {
            it.setObject(1, id)
            it.executeQuery().use { rows -> if (rows.next()) read(rows) else null }
        }

    private fun java.sql.Connection.ensure(id: UUID) {
        if (get(id) ==
            null
        ) {
            throw ApiException(404, ErrorCode.NOT_FOUND, "Utilisateur introuvable.")
        }
    }

    private fun read(rows: java.sql.ResultSet) =
        UserDto(
            rows.getObject("id", UUID::class.java).toString(),
            rows.getString("username"),
            rows.getString("display_name"),
            rows.getString("role"),
            rows.getBoolean("active"),
            rows.getBoolean("must_change_password"),
        )

    private fun validate(
        username: String,
        displayName: String,
        password: String,
        role: String,
    ) {
        if (username.isBlank() ||
            displayName.isBlank() ||
            password.length < 10 ||
            role !in roles
        ) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Données utilisateur invalides.")
        }
    }

    private val roles = setOf("AGENT", "SUPERVISOR", "ADMIN")
}
