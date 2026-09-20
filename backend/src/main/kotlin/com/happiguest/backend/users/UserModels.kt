package com.happiguest.backend.users

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val username: String,
    val displayName: String,
    val role: String,
    val active: Boolean,
    val mustChangePassword: Boolean = false,
)

@Serializable
data class CreateUserRequest(
    val username: String,
    val displayName: String,
    val password: String,
    val role: String,
)

@Serializable
data class UpdateUserRequest(
    val displayName: String,
    val role: String,
)

@Serializable
data class ResetPasswordRequest(
    val password: String,
)
