package com.happiguest.backend.events

import com.happiguest.backend.common.CurrentUser
import java.util.UUID

interface EventService {
    fun create(
        organizationId: UUID,
        input: CreateEventRequest,
        actor: CurrentUser,
    ): EventDto

    fun get(
        id: UUID,
        actor: CurrentUser,
    ): EventDto

    fun update(
        id: UUID,
        input: UpdateEventRequest,
        actor: CurrentUser,
        requestId: String,
    ): EventDto

    fun listForOrganization(
        organizationId: UUID,
        actor: CurrentUser,
    ): List<EventDto>
}
