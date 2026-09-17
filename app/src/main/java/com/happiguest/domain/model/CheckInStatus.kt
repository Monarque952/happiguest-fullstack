package com.happiguest.domain.model

enum class CheckInStatus(val label: String) {
    ACCEPTED("Accepté"),
    REFUSED("Refusé"),
    REVERSED("Annulé / Reversé"),
    INCIDENT("Incident");

    companion object {
        fun fromString(value: String): CheckInStatus {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: ACCEPTED
        }
    }
}
