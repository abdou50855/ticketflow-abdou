package com.ticketflow.notificationservice.services;

import com.ticketflow.notificationservice.entities.Notification;
import com.ticketflow.notificationservice.repos.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError((e) -> emitters.remove(emitter));
        return emitter;
    }

    public Notification recordNotification(String topic, String payload) {
        Notification notification = new Notification(topic, payload);
        Notification saved = notificationRepository.save(notification);
        broadcast(saved);
        return saved;
    }

    private void broadcast(Notification notification) {
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name("notification")
                        .data(notification));
            } catch (IOException e) {
                emitters.remove(emitter);
            }
        }
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }
}
