package com.happiguest.data.remote

import kotlinx.serialization.Serializable

enum class UserRoleDto {
    ADMIN,
    SUPERVISOR,
    AGENT,
}

data class ManagedUser(
    val id: String,
    val username: String,
    val displayName: String,
    val role: UserRoleDto,
    val active: Boolean,
)

data class CreateUserInput(
    val username: String,
    val displayName: String,
    val password: String,
    val role: UserRoleDto,
)

data class UpdateUserInput(
    val displayName: String,
    val role: UserRoleDto,
)

@Serializable
private data class CreateUserRequestDto(
    val username: String,
    val displayName: String,
    val password: String,
    val role: String,
)

@Serializable
private data class UpdateUserRequestDto(
    val displayName: String,
    val role: String,
)

@Serializable
private data class ResetPasswordRequestDto(val password: String)

class RemoteUserRepository(private val client: RemoteHttpClient) {
    suspend fun listUsers(): Result<List<ManagedUser>> = runCatchingCancellable {
        client.get<List<ApiUserDto>>(USERS_PATH).map { it.toManagedUser() }
    }

    suspend fun createUser(input: CreateUserInput): Result<ManagedUser> = runCatchingCancellable {
        client.post<ApiUserDto>(
            USERS_PATH,
            CreateUserRequestDto(input.username, input.displayName, input.password, input.role.name),
        ).toManagedUser()
    }

    suspend fun updateUser(id: String, input: UpdateUserInput): Result<ManagedUser> = runCatchingCancellable {
        client.patch<ApiUserDto>(
            "$USERS_PATH/$id",
            UpdateUserRequestDto(input.displayName, input.role.name),
        ).toManagedUser()
    }

    suspend fun setActive(id: String, active: Boolean): Result<ManagedUser> = runCatchingCancellable {
        client.post<ApiUserDto>("$USERS_PATH/$id/${if (active) "enable" else "disable"}").toManagedUser()
    }

    suspend fun resetPassword(id: String, password: String): Result<ManagedUser> = runCatchingCancellable {
        client.post<ApiUserDto>("$USERS_PATH/$id/reset-password", ResetPasswordRequestDto(password)).toManagedUser()
    }

    private fun ApiUserDto.toManagedUser() = ManagedUser(
        id = id,
        username = username,
        displayName = displayName,
        role = runCatching { UserRoleDto.valueOf(role) }.getOrDefault(UserRoleDto.AGENT),
        active = active,
    )

    private companion object {
        const val USERS_PATH = "api/v1/users"
    }
}
