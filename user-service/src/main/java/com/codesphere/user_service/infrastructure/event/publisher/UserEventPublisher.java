package com.codesphere.user_service.infrastructure.event.publisher;

import com.codesphere.user_service.infrastructure.event.common.user.UserRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Publisher for user-related domain events.
 * Encapsulates the logic for creating and publishing user events.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventPublisher {

    private static final String USER_REGISTERED_TOPIC = "user-registered";

    private final DomainEventPublisher domainEventPublisher;

    /**
     * Publishes a UserRegisteredEvent when a new user is registered.
     */
    public void publishUserRegistered(String correlationId, UUID userId, String email, String userType) {
        UserRegisteredEvent event = UserRegisteredEvent.create(
                correlationId,
                userId.toString(),
                email,
                userType);

        domainEventPublisher.publish(USER_REGISTERED_TOPIC, event);
        log.info("Published UserRegisteredEvent for user: {}", userId);
    }

    /**
     * Publishes a UserRegisteredEvent with auto-generated correlation ID.
     */
    public void publishUserRegistered(UUID userId, String email, String userType) {
        publishUserRegistered(UUID.randomUUID().toString(), userId, email, userType);
    }

    // Note: Additional event methods (user updated, deleted, password changed) can be added as needed
}
