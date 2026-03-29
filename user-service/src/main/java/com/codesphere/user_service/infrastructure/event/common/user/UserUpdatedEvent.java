package com.codesphere.user_service.infrastructure.event.common.user;

import com.codesphere.user_service.infrastructure.event.common.EventMetadata;
import com.codesphere.user_service.infrastructure.event.common.UserEvent;
import java.time.Instant;
import java.util.Map;

/**
 * Event published when a user's profile is updated.
 * Uses Java 21 record for immutability.
 */
public record UserUpdatedEvent(
        EventMetadata metadata,
        String userId,
        Map<String, Object> updatedFields,
        Instant updatedAt) implements UserEvent {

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
        return "USER_UPDATED";
    }

    public static UserUpdatedEvent create(String correlationId, String userId, Map<String, Object> updatedFields) {
        return new UserUpdatedEvent(
                EventMetadata.create(correlationId, userId, "USER_UPDATED"),
                userId,
                updatedFields,
                Instant.now());
    }
}
