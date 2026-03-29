package com.codesphere.event.common.inventory;

import com.codesphere.event.common.DomainEvent;

public record StockReleasedEvent(
    String eventId,
    String productId,
    Integer quantity,
    String orderId
) implements DomainEvent {}
