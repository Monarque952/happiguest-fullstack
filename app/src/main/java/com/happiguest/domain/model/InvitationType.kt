package com.happiguest.domain.model

enum class InvitationType(val label: String, val defaultCapacity: Int) {
    SINGLE("Individuel (Single)", 1),
    COUPLE("Couple", 2),
    GROUP("Groupe", 3);

    companion object {
        fun fromString(value: String): InvitationType {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: SINGLE
        }
    }
}
