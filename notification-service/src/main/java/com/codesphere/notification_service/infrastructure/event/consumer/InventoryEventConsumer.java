package com.codesphere.notification_service.infrastructure.event.consumer;

import com.codesphere.event.common.inventory.LowStockAlertEvent;
import com.codesphere.event.common.inventory.StockReplenishedEvent;
import com.codesphere.notification_service.application.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumes inventory-related events to send notifications.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "low-stock-alert", groupId = "notification-group")
    public void handleLowStockAlertEvent(LowStockAlertEvent event) {
        log.info("Received LowStockAlertEvent for product: {}", event.productId());

        notificationService.sendLowStockAlert(event.productId(), event.currentStock());
    }

    @KafkaListener(topics = "stock-replenished", groupId = "notification-group")
    public void handleStockReplenishedEvent(StockReplenishedEvent event) {
        log.info("Received StockReplenishedEvent for product: {}", event.productId());

        notificationService.sendRestockNotification(event.productId(), event.quantity());
    }
}