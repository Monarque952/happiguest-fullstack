package com.happiguest.backend.auth

import com.happiguest.backend.audit.writeAudit
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode
import com.happiguest.backend.database.DatabaseFactory
import java.security.MessageDigest
import java.security.SecureRandom
import java.sql.Connection
import java.time.Instant
import java.util.Base64
import java.util.UUID

class AuthService(
    private val database: DatabaseFactory,
    private val config: com.happiguest.backend.config.AppConfig,
    private val hasher: PasswordHasher = PasswordHasher(),
    private val jwt: JwtService = JwtService(config),
    private val rateLimiter: LoginRateLimiter =
        JdbcLoginRateLimiter(config.loginRateLimitMaxFailures, config.loginRateLimitWindowSeconds),
    private val random: SecureRandom = SecureRandom(),
) {
    fun bootstrapAdmin() {
        database.transaction {
            val userCount =
                prepareStatement("SELECT COUNT(*) FROM users").use { statement ->
                    statement.executeQuery().use { if (it.next()) it.getInt(1) else 0 }
                }
            if (userCount != 0) return@transaction
            val username = config.bootstrapAdminUsername?.let(UsernameNormalizer::stored)
            val password = config.bootstrapAdminPassword
            val displayName = config.bootstrapAdminDisplayName
            if (username.isNullOrBlank() || password.isNullOrBlank() || displayName.isNullOrBlank()) {
                if (config.environment != "development") {
                    error("Bootstrap admin configuration is required for an empty database outside development")
                }
                return@transaction
            }
            if (password.length < 10) {
                error("BOOTSTRAP_ADMIN_PASSWORD must contain at least 10 characters")
            }
            prepareStatement("INSERT INTO users(id, username, display_name, password_hash, role) VALUES (?, ?, ?, ?, 'ADMIN')").use {
                it.setObject(1, UUID.randomUUID())
                it.setString(2, username)
                it.setString(3, displayName)
                it.setString(4, hasher.hash(password))
                it.executeUpdate()
            }
        }
    }

    fun login(
        username: String,
        password: String,
        deviceId: String?,
        requestId: String,
    ): AuthResponse =
        database.transaction {
            val normalizedUsername = UsernameNormalizer.stored(username)
            val rateKey = UsernameNormalizer.key(normalizedUsername)
            if (!rateLimiter.check(this, rateKey)) {
                throw ApiException(429, ErrorCode.RATE_LIMITED, "Trop de tentatives. Réessayez plus tard.")
            }
            val user = findUser(normalizedUsername)
            if (user == null || !user.active || !hasher.verify(user.passwordHash, password)) {
                rateLimiter.failure(this, rateKey)
                throw invalidCredentials()
            }
            rateLimiter.success(this, rateKey)
            val response = createSession(user, deviceId)
            writeAudit(user.id, "LOGIN", "USER", user.id, requestId = requestId)
            response
        }

    fun refresh(rawToken: String): AuthResponse =
        database.transaction {
            val hash = sha256(rawToken)
            val user =
                prepareStatement(
                    """
                    SELECT u.id, u.username, u.display_name, u.password_hash, u.role, u.active, u.must_change_password
                    FROM refresh_tokens r JOIN users u ON u.id = r.user_id
                    WHERE r.token_hash = ? AND r.revoked_at IS NULL AND r.expires_at > CURRENT_TIMESTAMP
                    FOR UPDATE
                    """.trimIndent(),
                ).use { statement ->
                    statement.setString(1, hash)
                    statement.executeQuery().use { result ->
                        if (!result.next()) throw invalidCredentials()
                        readUser(result)
                    }
                }
            if (!user.active) throw ApiException(401, ErrorCode.UNAUTHORIZED, "Compte désactivé.")
            prepareStatement("UPDATE refresh_tokens SET revoked_at = CURRENT_TIMESTAMP WHERE token_hash = ?").use {
                it.setString(1, hash)
                it.executeUpdate()
            }
            createSession(user, null)
        }

    fun logout(
        rawToken: String,
        requestId: String,
    ) = database.transaction {
        val userId =
            prepareStatement("SELECT user_id FROM refresh_tokens WHERE token_hash = ?").use { statement ->
                statement.setString(1, sha256(rawToken))
                statement.executeQuery().use { rows -> if (rows.next()) rows.getObject(1, UUID::class.java) else null }
            }
        prepareStatement("UPDATE refresh_tokens SET revoked_at = CURRENT_TIMESTAMP WHERE token_hash = ? AND revoked_at IS NULL").use {
            it.setString(1, sha256(rawToken))
            it.executeUpdate()
        }
        writeAudit(userId, "LOGOUT", "USER", userId, requestId = requestId)
    }

    fun changePassword(
        userId: UUID,
        currentPassword: String,
        newPassword: String,
        requestId: String,
    ): AuthResponse =
        database.transaction {
            if (newPassword.length < 10 || newPassword == currentPassword) {
                throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Le nouveau mot de passe doit contenir au moins 10 caractères et être différent de l'ancien.")
            }
            val user = findUserByIdForUpdate(userId) ?: throw ApiException(401, ErrorCode.UNAUTHORIZED, "Session utilisateur invalide.")
            if (!hasher.verify(user.passwordHash, currentPassword)) {
                throw ApiException(401, ErrorCode.INVALID_CREDENTIALS, "Mot de passe actuel incorrect.")
            }
            prepareStatement("UPDATE users SET password_hash = ?, must_change_password = FALSE, updated_at = CURRENT_TIMESTAMP WHERE id = ?").use {
                it.setString(1, hasher.hash(newPassword))
                it.setObject(2, userId)
                it.executeUpdate()
            }
            prepareStatement("UPDATE refresh_tokens SET revoked_at = CURRENT_TIMESTAMP WHERE user_id = ? AND revoked_at IS NULL").use {
                it.setObject(1, userId)
                it.executeUpdate()
            }
            writeAudit(userId, "PASSWORD_CHANGED", "USER", userId, requestId = requestId)
            createSession(user.copy(mustChangePassword = false), null)
        }

    fun findUserById(id: UUID): PublicUser? =
        database.transaction {
            prepareStatement("SELECT id, username, display_name, role, active, must_change_password FROM users WHERE id = ?").use { statement ->
                statement.setObject(1, id)
                statement.executeQuery().use { result ->
                    if (result.next()) {
                        PublicUser(
                            result.getObject("id", UUID::class.java).toString(),
                            result.getString("username"),
                            result.getString("display_name"),
                            result.getString("role"),
                            result.getBoolean("active"),
                            result.getBoolean("must_change_password"),
                        )
                    } else {
                        null
                    }
                }
            }
        }

    private fun Connection.findUser(username: String): DbUser? =
        prepareStatement("SELECT id, username, display_name, password_hash, role, active, must_change_password FROM users WHERE lower(btrim(username)) = ?").use { statement ->
            statement.setString(1, UsernameNormalizer.key(username))
            statement.executeQuery().use { if (it.next()) readUser(it) else null }
        }

    private fun readUser(result: java.sql.ResultSet) =
        DbUser(
            result.getObject("id", UUID::class.java),
            result.getString("username"),
            result.getString("display_name"),
            result.getString("password_hash"),
            result.getString("role"),
            result.getBoolean("active"),
            result.getBoolean("must_change_password"),
        )

    private fun Connection.findUserByIdForUpdate(id: UUID): DbUser? =
        prepareStatement("SELECT id, username, display_name, password_hash, role, active, must_change_password FROM users WHERE id = ? FOR UPDATE").use { statement ->
            statement.setObject(1, id)
            statement.executeQuery().use { if (it.next()) readUser(it) else null }
        }

    private fun Connection.createSession(
        user: DbUser,
        deviceId: String?,
    ): AuthResponse {
        val (accessToken, expiresAt) = jwt.createAccessToken(AuthenticatedUser(user.id.toString(), user.username, user.role))
        val bytes = ByteArray(48)
        random.nextBytes(bytes)
        val rawRefresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        val refreshExpires = Instant.now().plusSeconds(config.refreshTokenTtlDays * 86_400)
        prepareStatement("INSERT INTO refresh_tokens(id, user_id, token_hash, device_id, expires_at) VALUES (?, ?, ?, ?, ?)").use {
            it.setObject(1, UUID.randomUUID())
            it.setObject(2, user.id)
            it.setString(3, sha256(rawRefresh))
            it.setString(4, deviceId)
            it.setTimestamp(5, java.sql.Timestamp.from(refreshExpires))
            it.executeUpdate()
        }
        return AuthResponse(
            accessToken,
            rawRefresh,
            expiresAt.toString(),
            PublicUser(user.id.toString(), user.username, user.displayName, user.role, user.active, user.mustChangePassword),
        )
    }

    private fun invalidCredentials() = ApiException(401, ErrorCode.UNAUTHORIZED, "Identifiants invalides.")

    private fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") {
            "%02x".format(it)
        }

    private data class DbUser(
        val id: UUID,
        val username: String,
        val displayName: String,
        val passwordHash: String,
        val role: String,
        val active: Boolean,
        val mustChangePassword: Boolean,
    )
}
