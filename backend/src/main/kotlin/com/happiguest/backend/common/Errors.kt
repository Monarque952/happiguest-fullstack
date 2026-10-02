package com.happiguest.backend.common

import kotlinx.serialization.Serializable

enum class ErrorCode {
    VALIDATION_ERROR,
    UNAUTHORIZED,
    FORBIDDEN,
    NOT_FOUND,
    CONFLICT,
    UNKNOWN_INVITATION,
    ALREADY_USED,
    CAPACITY_EXCEEDED,
    BLOCKED,
    CANCELLED,
    IDEMPOTENCY_CONFLICT,
    INVALID_CREDENTIALS,
    ACCOUNT_DISABLED,
    RATE_LIMITED,
    INTERNAL_ERROR,
    DATABASE_UNAVAILABLE,
    PASSWORD_CHANGE_REQUIRED,
    EVENT_CONTEXT_REQUIRED,
    INVITATION_LINK_NOT_FOUND,
    IDEMPOTENCY_KEY_REQUIRED,
    ACCESS_MISMATCH,
    INVALID_RSVP,
    RSVP_DEADLINE_PASSED,
    INVITATION_NOT_AVAILABLE,
}

class ApiException(
    val status: Int,
    val code: ErrorCode,
    override val message: String,
) : RuntimeException(message)

@Serializable
data class ErrorBody(
    val error: ErrorPayload,
)

@Serializable
data class ErrorPayload(
    val code: String,
    val message: String,
    val requestId: String,
    val details: Map<String, String> = emptyMap(),
)
