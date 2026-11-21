package com.ticketflow.customerservice.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class CustomerProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public CustomerProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishCustomerCreated(Long customerId, String json) {
        kafkaTemplate.send("ticketflow.customer.created", customerId.toString(), json);
        System.out.println("📤 Événement publié : customer.created pour le client " + customerId);
    }
}