package com.happiguest.data.fake

import com.happiguest.domain.model.AuditAction
import com.happiguest.domain.model.User
import com.happiguest.domain.repository.AuditRepository
import com.happiguest.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FakeAuthRepository(
    private val auditRepository: AuditRepository
) : AuthRepository {

    private val mutex = Mutex()
    private val _currentUser = MutableStateFlow<User?>(null)

    override fun observeCurrentUser(): Flow<User?> = _currentUser.asStateFlow()

    override suspend fun getCurrentUser(): User? = _currentUser.value

    override suspend fun login(username: String, password: String): Result<User> = mutex.withLock {
        val normalizedUsername = username.trim()
        val user = DemoData.demoUsers.find { normalizedUsername.equals(it.username, ignoreCase = true) }
        val expectedPass = when (user?.username) {
            "admin.landry" -> "admin123"
            "supervisor.ruth" -> "supervisor123"
            "agent.jean" -> "agent123"
            else -> null
        }

        if (user != null && password == expectedPass) {
                _currentUser.value = user
                auditRepository.recordLog(
                    userId = user.id,
                    userName = user.displayName,
                    action = AuditAction.LOGIN,
                    description = "Connexion réussie (${user.role.label})"
                )
                return@withLock Result.success(user)
        }

        Result.failure(IllegalArgumentException("Identifiant ou mot de passe incorrect. Comptes de démonstration : admin.landry/admin123, supervisor.ruth/supervisor123, agent.jean/agent123."))
    }

    override suspend fun logout(): Result<Unit> = mutex.withLock {
        val prev = _currentUser.value
        if (prev != null) {
            auditRepository.recordLog(
                userId = prev.id,
                userName = prev.displayName,
                action = AuditAction.LOGOUT,
                description = "Déconnexion de session (${prev.displayName})"
            )
        }
        _currentUser.value = null
        Result.success(Unit)
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<User> =
        Result.failure(UnsupportedOperationException("Le changement de mot de passe nécessite l'API."))

    override suspend fun switchRoleForDemo(user: User): Result<Unit> = mutex.withLock {
        _currentUser.value = user
        auditRepository.recordLog(
            userId = user.id,
            userName = user.displayName,
            action = AuditAction.LOGIN,
            description = "Bascule de profil de démonstration: ${user.displayName} (${user.role.label})"
        )
        Result.success(Unit)
    }

}
