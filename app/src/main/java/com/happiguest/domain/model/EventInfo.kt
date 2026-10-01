package com.happiguest.domain.model

data class EventInfo(
    val title: String = "Événement actif",
    val dateText: String = "Données en temps réel",
    val venue: String = "",
    val subtitle: String = "Contexte événementiel sélectionné"
)
