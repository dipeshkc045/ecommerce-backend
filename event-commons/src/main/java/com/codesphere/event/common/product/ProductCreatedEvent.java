package com.codesphere.event.common.product;

import com.codesphere.event.common.DomainEvent;
import java.math.BigDecimal;

public record ProductCreatedEvent(
    String eventId,
    String productId,
    String name,
    String description,
    BigDecimal price,
    Integer stockQuantity
) implements DomainEvent {}
