package com.codesphere.order_service.infrastructure.event.consumer;

import com.codesphere.event.common.inventory.StockReservedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumes inventory-related events to update order status.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryEventConsumer {

    @KafkaListener(topics = "stock-reserved", groupId = "order-group")
    public void handleStockReservedEvent(StockReservedEvent event) {
        log.info("Received StockReservedEvent for product: {} and order: {}",
            event.productId(), event.orderId());

        // Update order status based on inventory reservation
        // This could trigger order confirmation or other business logic
        log.info("Processing stock reservation confirmation for order: {}", event.orderId());
    }
}