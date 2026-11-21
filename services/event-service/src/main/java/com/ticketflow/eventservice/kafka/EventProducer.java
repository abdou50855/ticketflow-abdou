package com.ticketflow.eventservice.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public EventProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishEventPublished(Long eventId, String json) {
        kafkaTemplate.send("ticketflow.event.published", eventId.toString(), json);
        System.out.println("📤 Événement publié : event.published pour l'événement " + eventId);
    }

    public void publishEventCancelled(Long eventId, String json) {
        kafkaTemplate.send("ticketflow.event.cancelled", eventId.toString(), json);
        System.out.println("📤 Événement publié : event.cancelled pour l'événement " + eventId);
    }
}