package com.happiguest.feature.scanner

enum class ScannerMode(val label: String, val description: String) {
    ACCESS_CONTROL("Contrôle d'accès", "Scanne pour valider les entrées le jour de l'événement"),
    PREPARATION("Préparation", "Scanne pour assigner et créer rapidement les invitations en amont")
}
