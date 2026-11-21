package com.ticketflow.notificationservice.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {

    @KafkaListener(topics = "ticketflow.payment.succeeded", groupId = "notification-service")
    public void handlePaymentSucceeded(String message) {
        System.out.println("📧 [NOTIFICATION - PAIEMENT RÉUSSI] Confirmation envoyée : " + message);
    }

    @KafkaListener(topics = "ticketflow.payment.failed", groupId = "notification-service")
    public void handlePaymentFailed(String message) {
        System.out.println("⚠️ [NOTIFICATION - PAIEMENT ÉCHOUÉ] Alerte envoyée : " + message);
    }

    @KafkaListener(topics = "ticketflow.customer.created", groupId = "notification-service")
    public void handleCustomerCreated(String message) {
        System.out.println("👋 [NOTIFICATION - BIENVENUE] Email de bienvenue envoyé : " + message);
    }

    @KafkaListener(topics = "ticketflow.booking.confirmed", groupId = "notification-service")
    public void handleBookingConfirmed(String message) {
        System.out.println("✅ [NOTIFICATION - RÉSERVATION CONFIRMÉE] Billet envoyé : " + message);
    }

    @KafkaListener(topics = "ticketflow.booking.cancelled", groupId = "notification-service")
    public void handleBookingCancelled(String message) {
        System.out.println("❌ [NOTIFICATION - RÉSERVATION ANNULÉE] Annulation notifiée : " + message);
    }
}
