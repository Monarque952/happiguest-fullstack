package com.happiguest.backend.organizations

import com.happiguest.backend.common.CurrentUser
import java.util.UUID

interface OrganizationService {
    fun list(actor: CurrentUser): List<OrganizationDto>

    fun create(
        name: String,
        slug: String,
        actor: CurrentUser,
    ): OrganizationDto

    fun get(
        id: UUID,
        actor: CurrentUser,
    ): OrganizationDto

    fun update(
        id: UUID,
        body: UpdateOrganizationRequest,
        actor: CurrentUser,
        requestId: String,
    ): OrganizationDto

    fun archive(
        id: UUID,
        actor: CurrentUser,
        requestId: String,
    ): OrganizationDto

    fun restore(
        id: UUID,
        actor: CurrentUser,
        requestId: String,
    ): OrganizationDto
}
