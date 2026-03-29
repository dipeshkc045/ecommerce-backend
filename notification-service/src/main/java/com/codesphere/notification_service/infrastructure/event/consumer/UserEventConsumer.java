package com.codesphere.notification_service.infrastructure.event.consumer;

import com.codesphere.event.common.user.UserRegisteredEvent;
import com.codesphere.notification_service.application.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumes user-related events to send notifications.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "user-registered", groupId = "notification-group")
    public void handleUserRegisteredEvent(UserRegisteredEvent event) {
        log.info("Received UserRegisteredEvent for user: {}", event.userId());

        // Send welcome email
        notificationService.sendWelcomeEmail(event.email(), event.userId());
    }
}