package com.codesphere.event.common.order;

import com.codesphere.event.common.DomainEvent;
import com.codesphere.event.common.EventMetadata;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderPlacedEvent(
    EventMetadata metadata,
    String orderNumber,
    String userId,
    List<OrderItem> items,
    BigDecimal totalAmount,
    String currency,
    Instant timestamp
) implements DomainEvent {
    @Override
    public String eventId() {
        return metadata.getEventId();
    }

    public record OrderItem(
        String productId,
        String productName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice
    ) {}
}
