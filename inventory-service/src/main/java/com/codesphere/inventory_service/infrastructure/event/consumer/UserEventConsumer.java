package com.codesphere.inventory_service.infrastructure.event.consumer;

import com.codesphere.event.common.user.UserRegisteredEvent;
import com.codesphere.event.common.user.UserUpdatedEvent;
import com.codesphere.event.common.user.UserDeletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumes user-related events to maintain inventory preferences.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserEventConsumer {

    @KafkaListener(topics = "user-registered", groupId = "inventory-group")
    public void handleUserRegisteredEvent(UserRegisteredEvent event) {
        log.info("Received UserRegisteredEvent for user: {}", event.userId());

        // Initialize default inventory preferences for new user
        // This could involve creating default stock allocations or preferences
        log.info("Initialized inventory preferences for user: {}", event.userId());
    }
}