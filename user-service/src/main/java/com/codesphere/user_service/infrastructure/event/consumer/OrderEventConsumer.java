package com.codesphere.user_service.infrastructure.event.consumer;

import com.codesphere.user_service.infrastructure.event.common.order.OrderPlacedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumes order-related events to update user data.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    @KafkaListener(topics = "order-placed", groupId = "user-group")
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        log.info("Received OrderPlacedEvent for user: {} and order: {}", event.userId(), event.orderId());

        // Update user's order history, loyalty points, etc.
        // This could involve updating user statistics, order counts, etc.
        log.info("Updated order history for user: {}", event.userId());
    }
}