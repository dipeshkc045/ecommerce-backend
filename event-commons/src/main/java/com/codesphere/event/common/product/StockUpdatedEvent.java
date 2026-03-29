package com.codesphere.event.common.product;

import com.codesphere.event.common.DomainEvent;

public record StockUpdatedEvent(
    String eventId,
    String productId,
    Integer quantity
) implements DomainEvent {}
