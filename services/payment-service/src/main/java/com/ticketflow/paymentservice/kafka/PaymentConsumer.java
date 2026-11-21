package com.ticketflow.paymentservice.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentConsumer {

    private final PaymentProducer paymentProducer;

    public PaymentConsumer(PaymentProducer paymentProducer) {
        this.paymentProducer = paymentProducer;
    }

    @KafkaListener(topics = "ticketflow.booking.created", groupId = "payment-service")
    public void handleBookingCreated(String message) {
        System.out.println("📥 Message reçu dans payment-service [booking.created] : " + message);

        String bookingId = extractBookingId(message);
        boolean paymentSuccess = true;

        if (paymentSuccess) {
            String resultJson = "{\"event\":\"PaymentSucceeded\",\"bookingId\":" + bookingId + "}";
            paymentProducer.publishPaymentSucceeded(bookingId, resultJson);
        } else {
            String resultJson = "{\"event\":\"PaymentFailed\",\"bookingId\":" + bookingId + "}";
            paymentProducer.publishPaymentFailed(bookingId, resultJson);
        }
    }

    private String extractBookingId(String json) {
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
                if (sb.length() > 0) return sb.toString();
            }
        } catch (Exception ignored) {}
        return "unknown";
    }
}
