package com.happiguest.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.happiguest.domain.model.User
import com.happiguest.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Loading : SessionState
    data class Authenticated(val user: User) : SessionState
    data class Degraded(val user: User, val message: String) : SessionState
    data object Unauthenticated : SessionState
}

data class AuthUiState(
    val currentUser: User? = null,
    val sessionState: SessionState = SessionState.Loading,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        restoreSession()
        observeSessionChanges()
    }

    private fun observeSessionChanges() {
        viewModelScope.launch {
            authRepository.observeCurrentUser().collect { user ->
                if (_uiState.value.sessionState is SessionState.Loading) return@collect
                _uiState.update {
                    if (user == null) {
                        it.copy(
                            currentUser = null,
                            sessionState = SessionState.Unauthenticated,
                        )
                    } else if (it.currentUser?.id != user.id) {
                        it.copy(
                            currentUser = user,
                            sessionState = SessionState.Authenticated(user),
                            errorMessage = null,
                        )
                    } else {
                        it
                    }
                }
            }
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            val result = runCatching { authRepository.restoreSession() }.getOrElse { Result.failure(it) }
            result.fold(
                onSuccess = { restoredUser ->
                    _uiState.update {
                        it.copy(
                            currentUser = restoredUser,
                            sessionState = restoredUser?.let(SessionState::Authenticated)
                                ?: SessionState.Unauthenticated
                        )
                    }
                },
                onFailure = { error -> handleRestoreFailure(error) }
            )
        }
    }

    private suspend fun handleRestoreFailure(error: Throwable) {
        val cachedUser = authRepository.getCachedUser()
        if (cachedUser != null) {
            _uiState.update {
                it.copy(
                    currentUser = cachedUser,
                    sessionState = SessionState.Degraded(
                        cachedUser,
                        error.message ?: "Session distante indisponible"
                    ),
                    errorMessage = error.message
                )
            }
        } else {
            _uiState.update {
                it.copy(currentUser = null, sessionState = SessionState.Unauthenticated, errorMessage = error.message)
            }
        }
    }

    fun login(username: String, pin: String, onLoginSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.login(username, pin)
            result.fold(
                onSuccess = { user ->
                    _uiState.update {
                        it.copy(
                            currentUser = user,
                            sessionState = SessionState.Authenticated(user),
                            isLoading = false
                        )
                    }
                    onLoginSuccess()
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Échec de connexion") }
                }
            )
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(currentUser = null, sessionState = SessionState.Unauthenticated) }
            onLoggedOut()
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, onChanged: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.changePassword(currentPassword, newPassword).fold(
                onSuccess = { user ->
                    _uiState.update {
                        it.copy(currentUser = user, sessionState = SessionState.Authenticated(user), isLoading = false)
                    }
                    onChanged()
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Impossible de changer le mot de passe.") }
                },
            )
        }
    }

    companion object {
        fun provideFactory(
            authRepository: AuthRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(authRepository) as T
            }
        }
    }
}
