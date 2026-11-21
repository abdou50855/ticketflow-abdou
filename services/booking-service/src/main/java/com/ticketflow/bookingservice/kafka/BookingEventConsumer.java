package com.ticketflow.bookingservice.kafka;

import com.ticketflow.bookingservice.services.BookingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class BookingEventConsumer {

    private final BookingService bookingService;

    public BookingEventConsumer(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @KafkaListener(topics = "ticketflow.payment.succeeded", groupId = "booking-service")
    public void handlePaymentSucceeded(String message) {
        System.out.println("📥 Message reçu dans booking-service [payment.succeeded] : " + message);
        Long bookingId = extractBookingId(message);
        if (bookingId != null) {
            bookingService.confirmBooking(bookingId);
        }
    }

    @KafkaListener(topics = "ticketflow.payment.failed", groupId = "booking-service")
    public void handlePaymentFailed(String message) {
        System.out.println("📥 Message reçu dans booking-service [payment.failed] : " + message);
        Long bookingId = extractBookingId(message);
        if (bookingId != null) {
            bookingService.cancelBooking(bookingId);
        }
    }

    @KafkaListener(topics = "ticketflow.event.published", groupId = "booking-service")
    public void handleEventPublished(String message) {
        System.out.println("📥 Message reçu dans booking-service [event.published] : " + message);
    }

    @KafkaListener(topics = "ticketflow.event.cancelled", groupId = "booking-service")
    public void handleEventCancelled(String message) {
        System.out.println("📥 Message reçu dans booking-service [event.cancelled] : " + message);
    }

    private Long extractBookingId(String json) {
        try {
            int idx = json.indexOf("\"bookingId\":");
            if (idx != -1) {
                String sub = json.substring(idx + 12).trim();
                StringBuilder sb = new StringBuilder();
                for (char c : sub.toCharArray()) {
                    if (Character.isDigit(c)) {
                        sb.append(c);
                    } else if (sb.length() > 0) {
                        break;
                    }
                }
                if (sb.length() > 0) return Long.parseLong(sb.toString());
            }
        } catch (Exception ignored) {}
        return null;
    }
}
