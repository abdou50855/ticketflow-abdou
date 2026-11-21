package com.ticketflow.bookingservice.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class BookingEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public BookingEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishBookingCreated(Long bookingId, String json) {
        kafkaTemplate.send("ticketflow.booking.created", bookingId.toString(), json);
        System.out.println("📤 Événement publié : booking.created pour la réservation " + bookingId);
    }

    public void publishBookingConfirmed(Long bookingId, String json) {
        kafkaTemplate.send("ticketflow.booking.confirmed", bookingId.toString(), json);
        System.out.println("📤 Événement publié : booking.confirmed pour la réservation " + bookingId);
    }

    public void publishBookingCancelled(Long bookingId, String json) {
        kafkaTemplate.send("ticketflow.booking.cancelled", bookingId.toString(), json);
        System.out.println("📤 Événement publié : booking.cancelled pour la réservation " + bookingId);
    }
}
