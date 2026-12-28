package com.ticketflow.notificationservice.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketflow.notificationservice.entities.Notification;
import com.ticketflow.notificationservice.repos.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class NotificationService {

    private record UserEmitter(String username, boolean isAdmin, SseEmitter emitter) {}

    private final NotificationRepository notificationRepository;
    private final List<UserEmitter> emitters = new CopyOnWriteArrayList<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public SseEmitter subscribe(String username, boolean isAdmin) {
        SseEmitter emitter = new SseEmitter(0L);
        UserEmitter userEmitter = new UserEmitter(username, isAdmin, emitter);
        emitters.add(userEmitter);
        emitter.onCompletion(() -> emitters.remove(userEmitter));
        emitter.onTimeout(() -> emitters.remove(userEmitter));
        emitter.onError((e) -> emitters.remove(userEmitter));
        return emitter;
    }

    public Notification recordNotification(String topic, String payload) {
        String targetUsername = extractTargetUsername(payload);
        Notification notification = new Notification(topic, payload, targetUsername);
        Notification saved = notificationRepository.save(notification);
        broadcast(saved);
        return saved;
    }

    private String extractTargetUsername(String payload) {
        try {
            JsonNode root = objectMapper.readTree(payload);
            if (root.hasNonNull("customerUsername")) {
                return root.get("customerUsername").asText();
            }
            if (root.hasNonNull("username")) {
                return root.get("username").asText();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private void broadcast(Notification notification) {
        for (UserEmitter userEmitter : emitters) {
            boolean allowed = userEmitter.isAdmin()
                    || (notification.getTargetUsername() != null
                    && notification.getTargetUsername().equals(userEmitter.username()));

            if (!allowed) {
                continue;
            }

            try {
                userEmitter.emitter().send(SseEmitter.event()
                        .name("notification")
                        .data(notification));
            } catch (IOException e) {
                emitters.remove(userEmitter);
            }
        }
    }

    public List<Notification> getNotificationsForUser(String username, boolean isAdmin) {
        if (isAdmin) {
            return notificationRepository.findAllByOrderBySentAtDesc();
        }
        return notificationRepository.findByTargetUsernameOrderBySentAtDesc(username);
    }
}
