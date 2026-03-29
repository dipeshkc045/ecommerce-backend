package com.codesphere.user_service.infrastructure.event.common.order;

import com.codesphere.user_service.infrastructure.event.common.EventMetadata;
import com.codesphere.user_service.infrastructure.event.common.OrderEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Event published when a new order is placed.
 */
public record OrderPlacedEvent(
    EventMetadata metadata,
    String orderId,
    String userId,
    List<OrderItem> items,
    BigDecimal totalAmount,
    String currency,
    Instant placedAt
) implements OrderEvent {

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
        return orderId;
    }

    @Override
    public String eventType() {
        return "ORDER_PLACED";
    }

    public record OrderItem(
        String productId,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice
    ) {}
}