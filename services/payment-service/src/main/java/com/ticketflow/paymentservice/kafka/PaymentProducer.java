package com.ticketflow.paymentservice.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public PaymentProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPaymentSucceeded(String bookingId, String json) {
        kafkaTemplate.send("ticketflow.payment.succeeded", bookingId, json);
        System.out.println("📤 Événement publié : payment.succeeded pour la réservation " + bookingId);
    }

    public void publishPaymentFailed(String bookingId, String json) {
        kafkaTemplate.send("ticketflow.payment.failed", bookingId, json);
        System.out.println("📤 Événement publié : payment.failed pour la réservation " + bookingId);
    }
}
