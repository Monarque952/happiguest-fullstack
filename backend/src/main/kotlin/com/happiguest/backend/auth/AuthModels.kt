package com.happiguest.backend.auth

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
    val deviceId: String? = null,
)

@Serializable
data class RefreshRequest(
    val refreshToken: String,
)

@Serializable
data class LogoutRequest(
    val refreshToken: String,
)

@Serializable
data class PublicUser(
    val id: String,
    val username: String,
    val displayName: String,
    val role: String,
    val active: Boolean,
)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val accessTokenExpiresAt: String,
    val user: PublicUser,
)

data class AuthenticatedUser(
    val id: String,
    val username: String,
    val role: String,
)
