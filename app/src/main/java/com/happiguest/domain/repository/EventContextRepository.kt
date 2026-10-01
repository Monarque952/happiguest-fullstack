package com.happiguest.domain.repository

import com.happiguest.domain.model.EventMembership
import kotlinx.coroutines.flow.Flow

interface EventContextRepository {
    fun observeMemberships(): Flow<List<EventMembership>>
    fun observeSelectedEventId(): Flow<String?>
    suspend fun refresh(): Result<List<EventMembership>>
    suspend fun selectEvent(eventId: String): Result<Unit>
    suspend fun clear()
}
