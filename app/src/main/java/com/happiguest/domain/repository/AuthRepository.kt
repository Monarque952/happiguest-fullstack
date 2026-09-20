package com.happiguest.domain.repository

import com.happiguest.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeCurrentUser(): Flow<User?>
    suspend fun getCurrentUser(): User?
    suspend fun login(username: String, password: String): Result<User>
    suspend fun restoreSession(): Result<User?> = Result.success(getCurrentUser())
    suspend fun getCachedUser(): User? = getCurrentUser()
    suspend fun logout(): Result<Unit>
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<User>
    suspend fun switchRoleForDemo(user: User): Result<Unit>
}
