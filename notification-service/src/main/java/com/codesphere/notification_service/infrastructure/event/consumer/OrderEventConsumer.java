package com.codesphere.notification_service.infrastructure.event.consumer;

import com.codesphere.event.common.order.OrderPlacedEvent;
import com.codesphere.notification_service.application.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumes order-related events to send notifications.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "order-placed", groupId = "notification-group")
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        log.info("Received OrderPlacedEvent for order: {}", event.orderNumber());

        // Note: In a real implementation, you'd need to get the user's email
        // from a user service call or include it in the event
        // For now, we'll send to a placeholder email
        String customerEmail = "customer@example.com"; // Placeholder

        notificationService.sendOrderConfirmationEmail(
                customerEmail,
                event.orderNumber(),
                event.totalAmount().toString());
    }
}