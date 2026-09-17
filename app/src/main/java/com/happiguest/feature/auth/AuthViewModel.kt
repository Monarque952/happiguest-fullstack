package com.happiguest.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.happiguest.domain.model.User
import com.happiguest.domain.model.UserRole
import com.happiguest.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Loading : SessionState
    data class Authenticated(val user: User) : SessionState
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
    }

    private fun restoreSession() {
        viewModelScope.launch {
            runCatching { authRepository.getCurrentUser() }
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(
                            currentUser = user,
                            sessionState = user?.let(SessionState::Authenticated) ?: SessionState.Unauthenticated
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(currentUser = null, sessionState = SessionState.Unauthenticated, errorMessage = error.message)
                    }
                }
        }
    }

    fun loginAs(role: UserRole, onLoginSuccess: () -> Unit) {
        val (username, password) = when (role) {
            UserRole.AGENT -> "agent.jean" to "agent123"
            UserRole.SUPERVISOR -> "supervisor.ruth" to "supervisor123"
            UserRole.ADMIN -> "admin.landry" to "admin123"
        }
        login(username, password, onLoginSuccess)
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
