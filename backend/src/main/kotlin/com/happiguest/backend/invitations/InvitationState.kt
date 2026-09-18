package com.happiguest.backend.invitations

enum class InvitationCommand {
    BLOCK,
    UNBLOCK,
    CANCEL,
}

fun operationalStatus(
    admittedCount: Int,
    capacity: Int,
): String {
    require(capacity > 0) { "capacity must be positive" }
    require(admittedCount in 0..capacity) { "admittedCount must be within capacity" }
    return when {
        admittedCount == 0 -> "ACTIVE"
        admittedCount >= capacity -> "USED"
        else -> "PARTIALLY_USED"
    }
}

fun statusAfterUnblock(
    currentStatus: String,
    admittedCount: Int,
    capacity: Int,
): String {
    if (currentStatus == "CANCELLED") {
        throw IllegalStateException("CANCELLED invitations are terminal")
    }
    return operationalStatus(admittedCount, capacity)
}

fun transitionStatus(
    currentStatus: String,
    command: InvitationCommand,
): String {
    if (currentStatus == "CANCELLED" && command != InvitationCommand.CANCEL) {
        throw IllegalStateException("CANCELLED invitations are terminal")
    }
    return when (command) {
        InvitationCommand.BLOCK -> "BLOCKED"
        InvitationCommand.UNBLOCK -> currentStatus
        InvitationCommand.CANCEL -> "CANCELLED"
    }
}
