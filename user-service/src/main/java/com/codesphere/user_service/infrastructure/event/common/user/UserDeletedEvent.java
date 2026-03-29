package com.codesphere.user_service.infrastructure.event.common.user;

import com.codesphere.user_service.infrastructure.event.common.EventMetadata;
import com.codesphere.user_service.infrastructure.event.common.UserEvent;
import java.time.Instant;

/**
 * Event published when a user is deleted from the system.
 * Uses Java 21 record for immutability.
 */
public record UserDeletedEvent(
        EventMetadata metadata,
        String userId,
        String email,
        String reason,
        Instant deletedAt) implements UserEvent {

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
        return "USER_DELETED";
    }

    public static UserDeletedEvent create(String correlationId, String userId, String email, String reason) {
        return new UserDeletedEvent(
                EventMetadata.create(correlationId, userId, "USER_DELETED"),
                userId,
                email,
                reason,
                Instant.now());
    }
}
