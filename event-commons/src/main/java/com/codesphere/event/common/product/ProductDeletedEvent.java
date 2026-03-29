package com.codesphere.event.common.product;

import com.codesphere.event.common.DomainEvent;

public record ProductDeletedEvent(
    String eventId,
    String productId
) implements DomainEvent {}
