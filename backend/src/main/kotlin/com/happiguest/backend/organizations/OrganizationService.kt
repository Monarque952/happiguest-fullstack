package com.happiguest.backend.organizations

import com.happiguest.backend.common.CurrentUser
import java.util.UUID

interface OrganizationService {
    fun create(
        name: String,
        slug: String,
        actor: CurrentUser,
    ): OrganizationDto

    fun get(
        id: UUID,
        actor: CurrentUser,
    ): OrganizationDto
}
