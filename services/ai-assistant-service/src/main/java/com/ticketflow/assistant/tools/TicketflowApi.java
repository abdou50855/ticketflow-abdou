package com.ticketflow.assistant.tools;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Clients HTTP en lecture seule vers les autres microservices.
 * Les seules méthodes invoquées ici sont des GET : aucune écriture n'est exposée.
 */
@Component
public class TicketflowApi {

    private final RestClient events;
    private final RestClient bookings;

    public TicketflowApi(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder) {
        this.events = builder.baseUrl("http://event-service").build();
        this.bookings = builder.baseUrl("http://booking-service").build();
    }

    public List<EventDto> listEvents(String bearerToken) {
        return events.get()
                .uri("/api/events")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public EventDto getEvent(long id, String bearerToken) {
        return events.get()
                .uri("/api/events/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                .retrieve()
                .body(EventDto.class);
    }

    public List<BookingDto> myBookings(String bearerToken) {
        return bookings.get()
                .uri("/api/bookings/mine")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public record EventDto(
            Long id,
            String title,
            String description,
            String venue,
            LocalDateTime date,
            int capacity,
            double price) {
    }

    public record BookingDto(
            Long id,
            Long eventId,
            String eventTitle,
            int quantity,
            double totalAmount,
            String status) {
    }

    @Configuration
    static class RestClientConfig {

        @Bean
        @Primary
        RestClient.Builder restClientBuilder() {
            return RestClient.builder();
        }

        @Bean("loadBalancedRestClientBuilder")
        @LoadBalanced
        RestClient.Builder loadBalancedRestClientBuilder() {
            return RestClient.builder();
        }
    }
}
