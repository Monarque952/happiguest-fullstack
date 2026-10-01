package com.happiguest.domain.repository

import com.happiguest.domain.model.Statistics
import kotlinx.coroutines.flow.Flow

interface StatisticsRepository {
    fun observeStatistics(): Flow<Statistics>
    suspend fun getStatistics(): Result<Statistics>
    suspend fun clearCachedData() {}
}
