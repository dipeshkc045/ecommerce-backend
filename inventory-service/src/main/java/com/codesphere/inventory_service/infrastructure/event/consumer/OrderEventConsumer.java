package com.codesphere.inventory_service.infrastructure.event.consumer;

import com.codesphere.event.common.order.OrderPlacedEvent;
import com.codesphere.inventory_service.application.dto.request.ReserveStockRequest;
import com.codesphere.inventory_service.application.service.InventoryService;
import com.codesphere.inventory_service.shared.exception.InsufficientStockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumes order-related events to manage inventory reservations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final InventoryService inventoryService;

    // Assuming default warehouse ID for simplicity
    private static final Long DEFAULT_WAREHOUSE_ID = 1L;

    @KafkaListener(topics = "order-placed", groupId = "inventory-group")
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        log.info("Received OrderPlacedEvent for order: {}", event.orderNumber());

        boolean allReservationsSuccessful = true;

        // Reserve stock for each item in the order
        for (var item : event.items()) {
            try {
                ReserveStockRequest request = new ReserveStockRequest();
                request.setProductId(Long.valueOf(item.productId()));
                request.setWarehouseId(DEFAULT_WAREHOUSE_ID);
                request.setQuantity(item.quantity());
                request.setReservationRef(event.orderNumber());

                inventoryService.reserveStock(request);

                log.info("Successfully reserved {} units of product {} for order {}",
                        item.quantity(), item.productId(), event.orderNumber());
            } catch (InsufficientStockException e) {
                log.error("Failed to reserve stock for product {} in order {}: Insufficient stock",
                        item.productId(), event.orderNumber(), e);
                allReservationsSuccessful = false;
                // In a real scenario, you might want to release already reserved items
                // or publish a compensation event
            } catch (RuntimeException e) {
                log.error("Failed to reserve stock for product {} in order {}: {}",
                        item.productId(), event.orderNumber(), e.getMessage(), e);
                allReservationsSuccessful = false;
            }
        }

        if (!allReservationsSuccessful) {
            log.warn("Some stock reservations failed for order: {}", event.orderNumber());
            // Note: Consider publishing an order-cancellation or backorder event
        } else {
            log.info("All stock reservations completed successfully for order: {}", event.orderNumber());
        }
    }
}