package com.happiguest.domain.model

data class TableStat(
    val tableId: String,
    val tableName: String,
    val capacity: Int?,
    val assignedCount: Int,
    val admittedCount: Int
)

data class Statistics(
    val totalInvitations: Int = 0,
    val expectedGuests: Int = 0,
    val admittedGuests: Int = 0,
    val remainingGuests: Int = 0,
    val activeInvitations: Int = 0,
    val partiallyUsedInvitations: Int = 0,
    val usedInvitations: Int = 0,
    val blockedInvitations: Int = 0,
    val cancelledInvitations: Int = 0,
    val refusedAttempts: Int = 0,
    val tableStats: List<TableStat> = emptyList()
) {
    val checkInPercentage: Float
        get() = if (expectedGuests > 0) (admittedGuests.toFloat() / expectedGuests.toFloat()) * 100f else 0f
}
