package com.ticketflow.notificationservice.kafka;

import com.ticketflow.notificationservice.services.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {

    private final NotificationService notificationService;

    public NotificationConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "ticketflow.payment.succeeded", groupId = "notification-service")
    public void handlePaymentSucceeded(String message) {
        System.out.println("📧 [NOTIFICATION - PAIEMENT RÉUSSI] Confirmation envoyée : " + message);
        notificationService.recordNotification("ticketflow.payment.succeeded", message);
    }

    @KafkaListener(topics = "ticketflow.payment.failed", groupId = "notification-service")
    public void handlePaymentFailed(String message) {
        System.out.println("⚠️ [NOTIFICATION - PAIEMENT ÉCHOUÉ] Alerte envoyée : " + message);
        notificationService.recordNotification("ticketflow.payment.failed", message);
    }

    @KafkaListener(topics = "ticketflow.customer.created", groupId = "notification-service")
    public void handleCustomerCreated(String message) {
        System.out.println("👋 [NOTIFICATION - BIENVENUE] Email de bienvenue envoyé : " + message);
        notificationService.recordNotification("ticketflow.customer.created", message);
    }

    @KafkaListener(topics = "ticketflow.booking.confirmed", groupId = "notification-service")
    public void handleBookingConfirmed(String message) {
        System.out.println("✅ [NOTIFICATION - RÉSERVATION CONFIRMÉE] Billet envoyé : " + message);
        notificationService.recordNotification("ticketflow.booking.confirmed", message);
    }

    @KafkaListener(topics = "ticketflow.booking.cancelled", groupId = "notification-service")
    public void handleBookingCancelled(String message) {
        System.out.println("❌ [NOTIFICATION - RÉSERVATION ANNULÉE] Annulation notifiée : " + message);
        notificationService.recordNotification("ticketflow.booking.cancelled", message);
    }
}
