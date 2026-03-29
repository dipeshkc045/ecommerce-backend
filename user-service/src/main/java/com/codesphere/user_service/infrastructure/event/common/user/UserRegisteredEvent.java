package com.codesphere.user_service.infrastructure.event.common.user;

import com.codesphere.user_service.infrastructure.event.common.EventMetadata;
import com.codesphere.user_service.infrastructure.event.common.UserEvent;
import java.time.Instant;

/**
 * Event published when a new user registers in the system.
 * Uses Java 21 record for immutability.
 */
public record UserRegisteredEvent(
        EventMetadata metadata,
        String userId,
        String email,
        String userType,
        Instant registeredAt) implements UserEvent {

    @Override
    public String eventId() {
        return metadata.eventId();
    }

    @Override
    public String correlationId() {
        return metadata.correlationId();
    }

    @Override
    public Instant occurredAt() {
        return metadata.occurredAt();
    }

    @Override
    public int version() {
        return metadata.version();
    }

    @Override
    public String aggregateId() {
        return userId;
    }

    @Override
    public String eventType() {
        return "USER_REGISTERED";
    }

    public static UserRegisteredEvent create(String correlationId, String userId, String email, String userType) {
        return new UserRegisteredEvent(
                EventMetadata.create(correlationId, userId, "USER_REGISTERED"),
                userId,
                email,
                userType,
                Instant.now());
    }
}
