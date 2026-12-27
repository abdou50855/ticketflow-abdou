package com.ticketflow.paymentservice.kafka;

import com.ticketflow.paymentservice.services.PaymentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentConsumer {

    private final PaymentService paymentService;

    public PaymentConsumer(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @KafkaListener(topics = "ticketflow.booking.created", groupId = "payment-service")
    public void handleBookingCreated(String message) {
        System.out.println("📥 Réservation créée reçue dans payment-service [en attente de paiement] : " + message);
        Long bookingId = extractLongField(message, "\"bookingId\":", 0L);
        Double amount = extractDoubleField(message, "\"totalAmount\":", 0.0);

        if (bookingId > 0) {
            paymentService.registerPendingPayment(bookingId, amount);
        }
    }

    private Long extractLongField(String json, String key, Long defaultVal) {
        try {
            int idx = json.indexOf(key);
            if (idx != -1) {
                String sub = json.substring(idx + key.length()).trim();
                StringBuilder sb = new StringBuilder();
                for (char c : sub.toCharArray()) {
                    if (Character.isDigit(c)) sb.append(c);
                    else if (!sb.isEmpty()) break;
                }
                if (!sb.isEmpty()) return Long.parseLong(sb.toString());
            }
        } catch (Exception ignored) {}
        return defaultVal;
    }

    private Double extractDoubleField(String json, String key, Double defaultVal) {
        try {
            int idx = json.indexOf(key);
            if (idx != -1) {
                String sub = json.substring(idx + key.length()).trim();
                StringBuilder sb = new StringBuilder();
                for (char c : sub.toCharArray()) {
                    if (Character.isDigit(c) || c == '.') sb.append(c);
                    else if (!sb.isEmpty()) break;
                }
                if (!sb.isEmpty()) return Double.parseDouble(sb.toString());
            }
        } catch (Exception ignored) {}
        return defaultVal;
    }
}
