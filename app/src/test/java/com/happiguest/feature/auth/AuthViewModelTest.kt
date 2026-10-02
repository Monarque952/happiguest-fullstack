package com.happiguest.feature.auth

import com.happiguest.domain.model.User
import com.happiguest.domain.model.UserRole
import com.happiguest.domain.repository.AuthRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    private val user = User("u-1", "admin.landry", "Admin", UserRole.ADMIN)

    @Test
    fun sessionRestorationExposesLoadingThenAuthenticated() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val repository = ControlledAuthRepository()
        val viewModel = AuthViewModel(repository)
        assertTrue(viewModel.uiState.value.sessionState is SessionState.Loading)

        repository.restored.complete(user)
        advanceUntilIdle()

        assertEquals(SessionState.Authenticated(user), viewModel.uiState.value.sessionState)
        Dispatchers.resetMain()
    }

    @Test
    fun sessionRestorationExposesUnauthenticatedWhenNoSessionExists() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val repository = ControlledAuthRepository()
        val viewModel = AuthViewModel(repository)
        repository.restored.complete(null)
        advanceUntilIdle()
        assertEquals(SessionState.Unauthenticated, viewModel.uiState.value.sessionState)
        Dispatchers.resetMain()
    }

    @Test
    fun remoteSessionInvalidationClearsAuthenticatedState() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val repository = ControlledAuthRepository()
        val viewModel = AuthViewModel(repository)

        repository.restored.complete(user)
        advanceUntilIdle()
        repository.publishUser(user)
        advanceUntilIdle()
        repository.invalidateSession()
        advanceUntilIdle()

        assertEquals(SessionState.Unauthenticated, viewModel.uiState.value.sessionState)
        assertEquals(null, viewModel.uiState.value.currentUser)
        Dispatchers.resetMain()
    }

    private class ControlledAuthRepository : AuthRepository {
        val restored = CompletableDeferred<User?>()
        private val current = MutableStateFlow<User?>(null)

        override fun observeCurrentUser(): Flow<User?> = current.asStateFlow()
        override suspend fun getCurrentUser(): User? = restored.await()
        override suspend fun login(username: String, password: String): Result<User> = error("unused")
        override suspend fun logout(): Result<Unit> { current.value = null; return Result.success(Unit) }
        override suspend fun changePassword(currentPassword: String, newPassword: String): Result<User> =
            Result.success(User("u-1", "admin.landry", "Admin", UserRole.ADMIN))
        override suspend fun switchRoleForDemo(user: User): Result<Unit> { current.value = user; return Result.success(Unit) }

        fun publishUser(user: User) {
            current.value = user
        }

        fun invalidateSession() {
            current.value = null
        }
    }
}
