package com.ticketflow.assistant.tools;

import com.ticketflow.assistant.tools.TicketflowApi.BookingDto;
import com.ticketflow.assistant.tools.TicketflowApi.EventDto;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Locale;

@Component
public class TicketflowTools {

    public static final String TOKEN_KEY = "jwt";

    private final TicketflowApi api;
    private final CatalogTools catalogTools;
    private final CustomerBookingTools customerBookingTools;

    public TicketflowTools(TicketflowApi api) {
        this.api = api;
        this.catalogTools = new CatalogTools();
        this.customerBookingTools = new CustomerBookingTools();
    }

    public Object[] toolsForRole(String role) {
        if ("CUSTOMER".equalsIgnoreCase(role)) {
            return new Object[]{catalogTools, customerBookingTools};
        }
        return new Object[]{catalogTools};
    }

    public class CatalogTools {
        @Tool(description = "Recherche les événements au catalogue, avec un filtre facultatif sur le lieu/la ville ou un mot-clé du titre ou de la description.")
        public List<EventDto> searchEvents(
                @ToolParam(required = false, description = "Ville ou lieu recherché, par exemple Casablanca ou Rabat") String city,
                @ToolParam(required = false, description = "Mot-clé dans le titre ou la description") String query,
                ToolContext ctx) {

            List<EventDto> all = api.listEvents(token(ctx));
            if (all == null) {
                return List.of();
            }
            String c = norm(city);
            String q = norm(query);
            return all.stream()
                    .filter(e -> c == null || (e.venue() != null && e.venue().toLowerCase(Locale.ROOT).contains(c)))
                    .filter(e -> q == null
                            || (e.title() != null && e.title().toLowerCase(Locale.ROOT).contains(q))
                            || (e.description() != null && e.description().toLowerCase(Locale.ROOT).contains(q)))
                    .toList();
        }

        @Tool(description = "Renvoie la capacité et le prix d'un événement identifié par son numéro.")
        public String eventAvailability(
                @ToolParam(description = "Identifiant numérique de l'événement") long eventId,
                ToolContext ctx) {
            try {
                EventDto e = api.getEvent(eventId, token(ctx));
                if (e == null) {
                    return "Aucun événement trouvé pour l'identifiant " + eventId;
                }
                return "Événement %d (%s, %s, %s) : capacité %d places, prix %.2f MAD."
                        .formatted(e.id(), e.title(), e.venue(), e.date(), e.capacity(), e.price());
            } catch (RestClientResponseException ex) {
                if (ex.getStatusCode().value() == 404) {
                    return "Aucun événement trouvé pour l'identifiant " + eventId;
                }
                throw ex;
            }
        }
    }

    public class CustomerBookingTools {
        @Tool(description = "Récupère toujours en temps réel la liste complète des réservations du client connecté (identifiant, événement, quantité, montant total et statut).")
        public List<BookingDto> myBookings(ToolContext ctx) {
            try {
                List<BookingDto> list = api.myBookings(token(ctx));
                return list == null ? List.of() : list;
            } catch (RestClientResponseException ex) {
                if (ex.getStatusCode().value() == 403) {
                    return List.of();
                }
                throw ex;
            }
        }
    }

    private static String token(ToolContext ctx) {
        Object raw = ctx == null ? null : ctx.getContext().get(TOKEN_KEY);
        if (raw == null) {
            throw new IllegalStateException("Aucun jeton utilisateur dans le ToolContext");
        }
        return raw.toString();
    }

    private static String norm(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return s.trim().toLowerCase(Locale.ROOT);
    }
}
