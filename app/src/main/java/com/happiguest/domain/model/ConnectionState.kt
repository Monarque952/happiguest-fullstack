package com.happiguest.domain.model

enum class ConnectionState(val label: String) {
    CONNECTED("Connecté"),
    SERVER_UNAVAILABLE("Serveur indisponible"),
    AUTHENTICATION_REQUIRED("Authentification requise")
}
