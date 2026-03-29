package com.codesphere.user_service.infrastructure.event.common.user;

import com.codesphere.user_service.infrastructure.event.common.EventMetadata;
import com.codesphere.user_service.infrastructure.event.common.UserEvent;
import java.time.Instant;

/**
 * Event published when a user's password is changed.
 * Uses Java 21 record for immutability.
 * Note: Does not include the actual password for security reasons.
 */
public record PasswordChangedEvent(
        EventMetadata metadata,
        String userId,
        String email,
        boolean isReset,
        Instant changedAt) implements UserEvent {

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
        return "PASSWORD_CHANGED";
    }

    public static PasswordChangedEvent create(String correlationId, String userId, String email, boolean isReset) {
        return new PasswordChangedEvent(
                EventMetadata.create(correlationId, userId, "PASSWORD_CHANGED"),
                userId,
                email,
                isReset,
                Instant.now());
    }
}
