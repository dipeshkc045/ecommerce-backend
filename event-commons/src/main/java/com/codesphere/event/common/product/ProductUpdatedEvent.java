package com.codesphere.event.common.product;

import com.codesphere.event.common.DomainEvent;
import java.math.BigDecimal;

public record ProductUpdatedEvent(
    String eventId,
    String productId,
    String name,
    String description,
    BigDecimal price
) implements DomainEvent {}
