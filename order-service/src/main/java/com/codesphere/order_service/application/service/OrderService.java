package com.codesphere.order_service.application.service;

import com.codesphere.order_service.application.dto.request.CreateOrderRequest;
import com.codesphere.order_service.application.dto.response.OrderResponse;
import com.codesphere.order_service.domain.Order;

import java.util.List;

public interface OrderService {

    OrderResponse createOrder(CreateOrderRequest request);

    OrderResponse getOrderById(Long id);

    OrderResponse getOrderByOrderNumber(String orderNumber);

    List<OrderResponse> getOrdersByUserId(String userId);

    OrderResponse updateOrderStatus(Long id, Order.OrderStatus newStatus);
}