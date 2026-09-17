package com.happiguest.domain.model

data class Invitation(
    val id: String,
    val qrValue: String,
    val displayName: String,
    val type: InvitationType,
    val capacity: Int,
    val admittedCount: Int = 0,
    val tableId: String = "",
    val tableName: String = "",
    val phone: String = "",
    val notes: String = "",
    val status: InvitationStatus = InvitationStatus.ACTIVE,
    val guests: List<Guest> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val remainingCount: Int
        get() = (capacity - admittedCount).coerceAtLeast(0)

    val isFullyUsed: Boolean
        get() = admittedCount >= capacity

    val computedStatus: InvitationStatus
        get() = when {
            status == InvitationStatus.BLOCKED -> InvitationStatus.BLOCKED
            status == InvitationStatus.CANCELLED -> InvitationStatus.CANCELLED
            admittedCount >= capacity -> InvitationStatus.USED
            admittedCount > 0 -> InvitationStatus.PARTIALLY_USED
            else -> InvitationStatus.ACTIVE
        }

    val canAdmitGuests: Boolean
        get() = (status == InvitationStatus.ACTIVE || status == InvitationStatus.PARTIALLY_USED) && remainingCount > 0

    val truncatedQr: String
        get() = if (qrValue.length > 12) {
            "${qrValue.take(6)}...${qrValue.takeLast(4)}"
        } else {
            qrValue
        }
}
