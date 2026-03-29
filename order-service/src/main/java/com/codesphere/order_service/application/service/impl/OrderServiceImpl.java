package com.codesphere.order_service.application.service.impl;

import com.codesphere.event.common.EventMetadata;
import com.codesphere.event.common.order.OrderPlacedEvent;
import com.codesphere.order_service.application.dto.request.CreateOrderRequest;
import com.codesphere.order_service.application.dto.response.OrderResponse;
import com.codesphere.order_service.application.service.OrderService;
import com.codesphere.order_service.domain.Order;
import com.codesphere.order_service.domain.OrderItem;
import com.codesphere.order_service.infrastructure.event.publisher.OrderEventPublisher;
import com.codesphere.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.bouncycastle.crypto.agreement.jpake.JPAKEUtil.validateNotNull;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl extends BaseService implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher eventPublisher;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        // Generate order number
        String orderNumber = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Calculate total amount
        BigDecimal totalAmount = request.items().stream()
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Create order items
        List<OrderItem> orderItems = request.items().stream()
                .map(item -> OrderItem.builder()
                        .productId(item.productId())
                        .productName(item.productName())
                        .quantity(item.quantity())
                        .unitPrice(item.unitPrice())
                        .totalPrice(item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                        .build())
                .toList();

        // Create order
        Order order = Order.builder()
                .orderNumber(orderNumber)
                .userId(request.userId())
                .status(Order.OrderStatus.PENDING)
                .totalAmount(totalAmount)
                .currency(request.currency())
                .createdAt(Instant.now())
                .items(orderItems)
                .build();

        // Set bidirectional relationship
        orderItems.forEach(item -> item.setOrder(order));

        // Save order
        Order savedOrder = orderRepository.save(order);

        // Publish OrderPlacedEvent
        var event = new OrderPlacedEvent(
                EventMetadata.create(UUID.randomUUID().toString(), orderNumber, "ORDER_PLACED"),
                orderNumber,
                request.userId(),
                orderItems.stream()
                        .map(item -> new OrderPlacedEvent.OrderItem(
                                item.getProductId(),
                                item.getProductName(),
                                item.getQuantity(),
                                item.getUnitPrice(),
                                item.getTotalPrice()))
                        .toList(),
                totalAmount,
                request.currency(),
                Instant.now());
        eventPublisher.publish("order-placed", event);

        log.info("Created order {} for user {}", orderNumber, request.userId());
        return OrderResponse.from(savedOrder);
    }

    @Override
    @Cacheable(value = "orderCache", key = "#id")
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
        return OrderResponse.from(order);
    }

    @Override
    @Cacheable(value = "orderCache", key = "#orderNumber")
    public OrderResponse getOrderByOrderNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderNumber));
        return OrderResponse.from(order);
    }

    @Override
    @Cacheable(value = "userOrdersCache", key = "#userId")
    public List<OrderResponse> getOrdersByUserId(String userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(OrderResponse::from)
                .toList(); // Modern toList() for immutable collections
    }


    @Override
    @CacheEvict(value = { "orderCache", "userOrdersCache" }, key = "#id")
    @Transactional
    public OrderResponse updateOrderStatus(Long id, Order.OrderStatus newStatus) {

        validateNotNull(id, "Order id");
        validateNotNull(newStatus, "Order status");

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", String.valueOf(id)));

        order.setStatus(newStatus);
        order.setUpdatedAt(Instant.now());

        Order savedOrder = orderRepository.save(order);

        log.info("Updated order {} status to {}", order.getOrderNumber(), newStatus);

        return OrderResponse.from(savedOrder);
    }

}