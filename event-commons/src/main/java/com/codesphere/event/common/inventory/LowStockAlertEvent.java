package com.codesphere.event.common.inventory;

import com.codesphere.event.common.DomainEvent;

public record LowStockAlertEvent(
    String eventId,
    String productId,
    Integer currentStock
) implements DomainEvent {}
