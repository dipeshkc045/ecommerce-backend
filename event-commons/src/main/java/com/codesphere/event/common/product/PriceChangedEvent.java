package com.codesphere.event.common.product;

import com.codesphere.event.common.DomainEvent;
import java.math.BigDecimal;

public record PriceChangedEvent(
    String eventId,
    String productId,
    BigDecimal oldPrice,
    BigDecimal newPrice
) implements DomainEvent {}
