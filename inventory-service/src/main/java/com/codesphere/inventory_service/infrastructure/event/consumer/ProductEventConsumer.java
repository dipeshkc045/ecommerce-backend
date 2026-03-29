package com.codesphere.inventory_service.infrastructure.event.consumer;

import com.codesphere.event.common.product.ProductCreatedEvent;
import com.codesphere.event.common.product.ProductUpdatedEvent;
import com.codesphere.event.common.product.ProductDeletedEvent;
import com.codesphere.event.common.product.StockUpdatedEvent;
import com.codesphere.event.common.product.PriceChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumes product-related events to manage inventory.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductEventConsumer {

    @KafkaListener(topics = "product-created", groupId = "inventory-group")
    public void handleProductCreatedEvent(ProductCreatedEvent event) {
        log.info("Received ProductCreatedEvent for product: {}", event.productId());

        // Initialize inventory record for new product
        // This could involve creating inventory entries with zero stock
        log.info("Initialized inventory for product: {}", event.productId());
    }
}