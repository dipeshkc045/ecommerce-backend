package com.codesphere.event.common.inventory;

import com.codesphere.event.common.DomainEvent;

public record StockReplenishedEvent(
    String eventId,
    String productId,
    Integer quantity,
    String source,
    String reference
) implements DomainEvent {
    public static StockReplenishedEvent create(String eventId, String productId, Integer quantity, String source, String reference) {
        return new StockReplenishedEvent(eventId, productId, quantity, source, reference);
    }
}
