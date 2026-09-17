package com.happiguest.domain.model

enum class InvitationStatus(val label: String) {
    ACTIVE("Active"),
    PARTIALLY_USED("Partiellement utilisée"),
    USED("Déjà utilisée"),
    BLOCKED("Bloquée"),
    CANCELLED("Annulée");

    val isUsable: Boolean
        get() = this == ACTIVE || this == PARTIALLY_USED

    companion object {
        fun fromString(value: String): InvitationStatus {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: ACTIVE
        }
    }
}
