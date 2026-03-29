package com.codesphere.order_service.application.dto.response;

import com.codesphere.order_service.domain.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Immutable response DTO using modern record pattern.
 * Provides thread-safety and clean API responses.
 */
public record OrderResponse(
        Long id,
        String orderNumber,
        String userId,
        Order.OrderStatus status,
        BigDecimal totalAmount,
        String currency,
        Instant createdAt,
        Instant updatedAt,
        List<OrderItemResponse> items) {
    /**
     * Immutable order item response record.
     */
    public record OrderItemResponse(
            Long id,
            String productId,
            String productName,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal totalPrice) {
    }

    /**
     * Factory method to create OrderResponse from Order entity.
     * Uses modern stream API for clean data transformation.
     */
    public static OrderResponse from(Order order) {
        List<OrderItemResponse> items = order.getItems() != null
                ? order.getItems().stream()
                        .map(item -> new OrderItemResponse(
                                item.getId(),
                                item.getProductId(),
                                item.getProductName(),
                                item.getQuantity(),
                                item.getUnitPrice(),
                                item.getTotalPrice()))
                        .toList() // Java 17+ toList() for immutable collections
                : List.of();

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getUserId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCurrency(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                items);
    }

    /**
     * Checks if the order is in a completed state.
     */
    public boolean isCompleted() {
        return status == Order.OrderStatus.DELIVERED;
    }

    /**
     * Checks if the order can be cancelled.
     */
    public boolean canBeCancelled() {
        return switch (status) {
            case PENDING, CONFIRMED, PROCESSING -> true;
            case SHIPPED, DELIVERED, CANCELLED -> false;
        };
    }
}