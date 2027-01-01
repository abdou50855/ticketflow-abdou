package com.ticketflow.assistant.api;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;

public record Recommendations(
        @JsonPropertyDescription("Au plus 3 événements recommandés, pertinents par rapport à la demande")
        List<Pick> picks) {

    public record Pick(
            @JsonPropertyDescription("Identifiant exact renvoyé par l'outil")
            long id,
            @JsonPropertyDescription("Titre exact de l'événement")
            String title,
            @JsonPropertyDescription("Ville exacte de l'événement")
            String city,
            @JsonPropertyDescription("Prix unitaire en dirhams, 0 si gratuit")
            double price,
            @JsonPropertyDescription("Une phrase expliquant pourquoi ce choix correspond à la demande")
            String reason) {
    }
}
