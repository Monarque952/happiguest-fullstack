package com.happiguest.domain.model

enum class AuditAction(val label: String) {
    INVITATION_CREATED("Création invitation"),
    INVITATION_UPDATED("Modification invitation"),
    INVITATION_CANCELLED("Annulation invitation"),
    INVITATION_DELETED("Suppression invitation"),
    CHECKIN_CREATED("Entrée validée"),
    CHECKIN_REVERSED("Entrée annulée / reversée"),
    INVITATION_BLOCKED("Invitation bloquée"),
    INVITATION_UNBLOCKED("Invitation débloquée"),
    TABLE_CREATED("Création table"),
    TABLE_UPDATED("Modification table"),
    TABLE_DELETED("Suppression table"),
    LOGIN("Connexion utilisateur"),
    LOGOUT("Déconnexion utilisateur"),
    UNKNOWN_QR_SCANNED("QR code inconnu scanné")
}
