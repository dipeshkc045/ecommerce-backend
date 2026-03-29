package com.codesphere.user_service.infrastructure.event.common;

import java.time.Instant;
import java.util.UUID;

/**
 * Base metadata record for all domain events.
 * Uses Java 21 record for immutability and conciseness.
 */
public record EventMetadata(
        String eventId,
        String correlationId,
        Instant occurredAt,
        int version,
        String aggregateId,
        String eventType) {

    /**
     * Creates event metadata with auto-generated event ID and current timestamp
     */
    public static EventMetadata create(String correlationId, String aggregateId, String eventType) {
        return new EventMetadata(
                UUID.randomUUID().toString(),
                correlationId,
                Instant.now(),
                1,
                aggregateId,
                eventType);
    }

    /**
     * Creates event metadata with auto-generated correlation ID
     */
    public static EventMetadata createWithNewCorrelation(String aggregateId, String eventType) {
        return create(UUID.randomUUID().toString(), aggregateId, eventType);
    }
}
