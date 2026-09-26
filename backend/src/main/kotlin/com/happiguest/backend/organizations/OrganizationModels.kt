package com.happiguest.backend.organizations

import kotlinx.serialization.Serializable

@Serializable
data class OrganizationDto(
    val id: String,
    val name: String,
    val slug: String,
)

@Serializable
data class CreateOrganizationRequest(
    val name: String,
    val slug: String,
)
