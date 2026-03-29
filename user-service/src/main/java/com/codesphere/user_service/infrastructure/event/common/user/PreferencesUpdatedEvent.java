package com.codesphere.user_service.infrastructure.event.common.user;

import com.codesphere.user_service.infrastructure.event.common.EventMetadata;
import com.codesphere.user_service.infrastructure.event.common.UserEvent;
import java.time.Instant;
import java.util.Map;

/**
 * Event published when a user's preferences are updated.
 * Uses Java 21 record for immutability.
 */
public record PreferencesUpdatedEvent(
        EventMetadata metadata,
        String userId,
        Map<String, Object> preferences,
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
        return "PREFERENCES_UPDATED";
    }

    public static PreferencesUpdatedEvent create(String correlationId, String userId, Map<String, Object> preferences) {
        return new PreferencesUpdatedEvent(
                EventMetadata.create(correlationId, userId, "PREFERENCES_UPDATED"),
                userId,
                preferences,
                Instant.now());
    }
}
