package com.codesphere.event.common.inventory;

import com.codesphere.event.common.DomainEvent;
import java.time.Instant;

public record StockReservedEvent(
    String eventId,
    String reservationId,
    String productId,
    String orderId,
    Integer quantity,
    Instant expiry
) implements DomainEvent {
    public static StockReservedEvent create(String eventId, String reservationId, String productId, String orderId, Integer quantity, Instant expiry) {
        return new StockReservedEvent(eventId, reservationId, productId, orderId, quantity, expiry);
    }
}
