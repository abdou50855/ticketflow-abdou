package com.ticketflow.notificationservice.repos;

import com.ticketflow.notificationservice.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByTargetUsernameOrderBySentAtDesc(String targetUsername);
    List<Notification> findAllByOrderBySentAtDesc();
}
