package com.happiguest.domain.model

sealed interface CheckInResult {
    data class Success(
        val checkIn: CheckIn,
        val updatedInvitation: Invitation,
        val message: String
    ) : CheckInResult

    data class AlreadyUsed(
        val invitation: Invitation,
        val lastAdmittedTime: Long? = null,
        val message: String = "Cette invitation a déjà été entièrement utilisée."
    ) : CheckInResult

    data class CapacityExceeded(
        val invitation: Invitation,
        val requestedCount: Int,
        val remainingCount: Int,
        val message: String = "Le nombre de personnes demandées dépasse les places restantes."
    ) : CheckInResult

    data class Blocked(
        val invitation: Invitation,
        val message: String = "Cette invitation est bloquée. Veuillez contacter un superviseur."
    ) : CheckInResult

    data class Cancelled(
        val invitation: Invitation,
        val message: String = "Cette invitation a été annulée."
    ) : CheckInResult

    data class UnknownInvitation(
        val qrValue: String,
        val message: String = "QR code non reconnu dans la base des invitations."
    ) : CheckInResult

    data class Conflict(
        val message: String = "Conflit d'accès : opération concurrente ou déjà validée.",
        val invitation: Invitation? = null
    ) : CheckInResult

    data class NetworkError(
        val message: String = "Erreur réseau : impossible de joindre le serveur d'accès."
    ) : CheckInResult

    data class Unauthorized(
        val message: String = "Action non autorisée : permissions insuffisantes pour ce rôle."
    ) : CheckInResult

    data class AccessDenied(
        val message: String = "Accès refusé par le contrôle d'accès."
    ) : CheckInResult

    data class ServerError(
        val message: String = "Erreur interne du serveur lors du contrôle d'accès.",
        val code: Int? = null
    ) : CheckInResult

    data class Error(
        val message: String,
        val cause: Throwable? = null
    ) : CheckInResult
}
