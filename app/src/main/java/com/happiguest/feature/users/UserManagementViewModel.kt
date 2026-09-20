package com.happiguest.feature.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.happiguest.data.remote.CreateUserInput
import com.happiguest.data.remote.ManagedUser
import com.happiguest.data.remote.RemoteUserRepository
import com.happiguest.data.remote.UpdateUserInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserManagementUiState(
    val users: List<ManagedUser> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

class UserManagementViewModel(
    private val repository: RemoteUserRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(UserManagementUiState())
    val uiState: StateFlow<UserManagementUiState> = _uiState.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.listUsers()
                .onSuccess { users -> _uiState.update { it.copy(users = users, isLoading = false) } }
                .onFailure { error -> _uiState.update { it.copy(isLoading = false, error = error.message ?: "Impossible de charger les utilisateurs.") } }
        }
    }

    fun create(input: CreateUserInput) {
        execute("Utilisateur créé.") { repository.createUser(input) }
    }

    fun update(id: String, input: UpdateUserInput) {
        execute("Utilisateur mis à jour.") { repository.updateUser(id, input) }
    }

    fun setActive(id: String, active: Boolean) {
        execute(if (active) "Utilisateur activé." else "Utilisateur désactivé.") {
            repository.setActive(id, active)
        }
    }

    fun resetPassword(id: String, password: String) {
        execute("Mot de passe réinitialisé.") { repository.resetPassword(id, password) }
    }

    private fun execute(message: String, operation: suspend () -> Result<ManagedUser>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, message = null, error = null) }
            operation()
                .onSuccess { user ->
                    _uiState.update { state ->
                        state.copy(
                            users = state.users.filterNot { it.id == user.id } + user,
                            isSaving = false,
                            message = message,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isSaving = false, error = error.message ?: "Opération impossible.") }
                }
        }
    }
}
