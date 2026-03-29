package com.codesphere.product.infrastructure.event.consumer;

import com.codesphere.product.infrastructure.event.dto.OrderItem;
import com.codesphere.product.infrastructure.event.dto.OrderPlacedEvent;
import com.codesphere.product.application.service.IInventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumer for Order events.
 * Handles order-related events and updates inventory accordingly.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final IInventoryService inventoryService;

    @KafkaListener(topics = "order-placed", groupId = "product-group")
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        log.info("Received OrderPlacedEvent: orderId={}, items={}", event.getOrderId(), event.getItems().size());

        for (OrderItem item : event.getItems()) {
            try {
                inventoryService.reserveStock(item.getProductId(), item.getQuantity());
                log.info("Reserved stock for product {} quantity {}", item.getProductId(), item.getQuantity());
            } catch (Exception e) {
                log.error("Failed to reserve stock for product {}: {}", item.getProductId(), e.getMessage());
                // TODO: Publish StockReservationFailedEvent for compensation
            }
        }
    }
}
