package com.ticketflow.notificationservice.services;

import com.ticketflow.notificationservice.entities.Notification;
import com.ticketflow.notificationservice.repos.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification recordNotification(String topic, String payload) {
        Notification notification = new Notification(topic, payload);
        return notificationRepository.save(notification);
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }
}
