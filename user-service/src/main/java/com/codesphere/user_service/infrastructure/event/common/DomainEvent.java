package com.codesphere.user_service.infrastructure.event.common;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.time.Instant;

/**
 * Base interface for all domain events in the system.
 * Uses sealed interface pattern (Java 17+) to ensure type safety.
 * All events must include metadata for tracing and correlation.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, property = "@type")
public sealed interface DomainEvent permits UserEvent, ProductEvent, InventoryEvent, OrderEvent {

    /**
     * Unique identifier for this event instance
     */
    String eventId();

    /**
     * Correlation ID for tracing across services
     */
    String correlationId();

    /**
     * Timestamp when the event occurred
     */
    Instant occurredAt();

    /**
     * Version of the event schema for evolution support
     */
    default int version() {
        return 1;
    }

    /**
     * The aggregate ID that this event relates to
     */
    String aggregateId();

    /**
     * Type of the event for routing and filtering
     */
    String eventType();
}
