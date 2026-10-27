package com.happiguest.data.remote

import com.happiguest.domain.model.User
import com.happiguest.domain.model.UserRole
import com.happiguest.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class RemoteAuthRepository(
    private val client: RemoteHttpClient,
    private val sessionStore: SessionStore,
) : AuthRepository {
    private val currentUser = MutableStateFlow<User?>(sessionStore.loadCachedUser())

    init {
        client.setSessionInvalidationListener {
            currentUser.value = null
        }
    }

    override fun observeCurrentUser(): Flow<User?> = currentUser.asStateFlow()

    override suspend fun getCurrentUser(): User? = currentUser.value

    override suspend fun getCachedUser(): User? = sessionStore.loadCachedUser()

    override suspend fun restoreSession(): Result<User?> {
        if (sessionStore.loadSession() == null) {
            currentUser.value = null
            return Result.success(null)
        }
        return runCatchingCancellable {
            val dto = client.get<ApiUserDto>("api/v1/auth/me")
            val user = dto.toDomain()
            sessionStore.saveCachedUser(user)
            currentUser.value = user
            user
        }.recoverCatching { error ->
            if (error is RemoteApiException && (error.code == "UNAUTHORIZED" || error.code == "ACCOUNT_DISABLED")) {
                sessionStore.clearSession()
                currentUser.value = null
                throw error
            }
            throw error
        }
    }

    override suspend fun login(username: String, password: String): Result<User> = runCatchingCancellable {
        val normalizedUsername = username.trim()
        val response = client.unauthenticatedPost<AuthResponseDto>(
            "api/v1/auth/login",
            LoginRequestDto(username = normalizedUsername, password = password),
        )
        val tokens = SessionTokens(response.accessToken, response.refreshToken, response.accessTokenExpiresAt)
        sessionStore.saveSession(tokens)
        val user = response.user.toDomain()
        sessionStore.saveCachedUser(user)
        currentUser.value = user
        user
    }

    override suspend fun logout(): Result<Unit> = runCatchingCancellable {
        sessionStore.loadSession()?.let { tokens ->
            runCatchingCancellable { client.unauthenticatedPostNoContent("api/v1/auth/logout", LogoutRequestDto(tokens.refreshToken)) }
        }
        sessionStore.clearSession()
        currentUser.value = null
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<User> = runCatchingCancellable {
        val response = client.post<AuthResponseDto>(
            "api/v1/auth/change-password",
            ChangePasswordRequestDto(currentPassword, newPassword),
        )
        sessionStore.saveSession(SessionTokens(response.accessToken, response.refreshToken, response.accessTokenExpiresAt))
        response.user.toDomain().also { user ->
            sessionStore.saveCachedUser(user)
            currentUser.value = user
        }
    }

    override suspend fun switchRoleForDemo(user: User): Result<Unit> =
        Result.failure(UnsupportedOperationException("Les changements de rôle de démonstration sont désactivés."))

    private fun ApiUserDto.toDomain(): User = User(id, username, displayName, UserRole.fromString(role), mustChangePassword)
}
