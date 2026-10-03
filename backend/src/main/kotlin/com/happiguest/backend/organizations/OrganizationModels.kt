package com.happiguest.backend.organizations

import kotlinx.serialization.Serializable

@Serializable
data class OrganizationDto(
    val id: String,
    val name: String,
    val slug: String,
    val status: OrganizationStatus = OrganizationStatus.ACTIVE,
    val archivedAt: String? = null,
)

@Serializable
enum class OrganizationStatus {
    ACTIVE,
    ARCHIVED,
}

@Serializable
data class CreateOrganizationRequest(
    val name: String,
    val slug: String,
)

@Serializable
data class UpdateOrganizationRequest(
    val name: String,
    val slug: String,
)
