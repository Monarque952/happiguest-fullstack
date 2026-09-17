package com.happiguest.domain.model

enum class UserRole(val label: String) {
    ADMIN("Administrateur"),
    SUPERVISOR("Superviseur"),
    AGENT("Agent d'accueil");

    val canAccessPreparation: Boolean
        get() = this == ADMIN

    val canManageInvitations: Boolean
        get() = this == ADMIN

    val canCreateInvitation: Boolean
        get() = this == ADMIN

    val canEditInvitation: Boolean
        get() = this == ADMIN

    val canDeleteInvitation: Boolean
        get() = this == ADMIN

    val canCancelInvitation: Boolean
        get() = this == ADMIN || this == SUPERVISOR

    val canBlockInvitation: Boolean
        get() = this == ADMIN || this == SUPERVISOR

    val canManageTables: Boolean
        get() = this == ADMIN

    val canViewAudit: Boolean
        get() = this == ADMIN || this == SUPERVISOR

    val canViewStatistics: Boolean
        get() = this == ADMIN || this == SUPERVISOR

    val canReverseCheckIn: Boolean
        get() = this == ADMIN || this == SUPERVISOR

    val canViewFullQr: Boolean
        get() = this == ADMIN

    val canCopyQr: Boolean
        get() = false

    companion object {
        fun fromString(value: String): UserRole {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: AGENT
        }
    }
}
