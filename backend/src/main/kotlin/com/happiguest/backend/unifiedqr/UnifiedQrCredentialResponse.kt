package com.happiguest.backend.unifiedqr

import kotlinx.serialization.Serializable

@Serializable
data class UnifiedQrCredentialResponse(
    val credentialId: String,
    val invitationId: String,
    val url: String,
    val version: Int,
    val rotated: Boolean,
)
