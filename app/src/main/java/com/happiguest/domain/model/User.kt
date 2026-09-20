package com.happiguest.domain.model

data class User(
    val id: String,
    val username: String,
    val displayName: String,
    val role: UserRole,
    val mustChangePassword: Boolean = false,
)
