package com.codesphere.order_service.presentation.controller;

import com.codesphere.order_service.application.dto.request.CreateOrderRequest;
import com.codesphere.order_service.application.dto.response.OrderResponse;
import com.codesphere.order_service.application.service.OrderService;
import com.codesphere.order_service.domain.Order;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Order Service using modern Spring features.
 * Implements clean API design with comprehensive OpenAPI documentation.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Order Service", description = "High-performance order management endpoints")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Create a new order",
            description = "Creates an order with inventory validation and event publishing")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        log.info("Creating order for user: {}", request.userId());
        OrderResponse response = orderService.createOrder(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID",
            description = "Retrieves order details with caching for performance")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order found"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<OrderResponse> getOrderById(
            @Parameter(description = "Order ID", required = true)
            @PathVariable Long id) {

        log.debug("Fetching order with ID: {}", id);
        OrderResponse response = orderService.getOrderById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/number/{orderNumber}")
    @Operation(summary = "Get order by order number",
            description = "Retrieves order by unique order number")
    public ResponseEntity<OrderResponse> getOrderByOrderNumber(
            @Parameter(description = "Order number", required = true)
            @PathVariable String orderNumber) {

        log.debug("Fetching order with number: {}", orderNumber);
        OrderResponse response = orderService.getOrderByOrderNumber(orderNumber);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get orders by user ID",
            description = "Retrieves all orders for a specific user with caching")
    public ResponseEntity<List<OrderResponse>> getOrdersByUserId(
            @Parameter(description = "User ID", required = true)
            @PathVariable String userId) {

        log.debug("Fetching orders for user: {}", userId);
        List<OrderResponse> response = orderService.getOrdersByUserId(userId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    @Operation(
            summary = "Update order status",
            description = "Updates order status with cache invalidation"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid status"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @Parameter(description = "Order ID", required = true)
            @PathVariable
            @NotNull(message = "Order id must not be null")
            Long id,
            @Parameter(
                    description = "New status",
                    required = true,
                    schema = @Schema(
                            type = "string",
                            allowableValues = {
                                    "CREATED",
                                    "PAID",
                                    "SHIPPED",
                                    "DELIVERED",
                                    "CANCELLED"
                            }
                    )
            )
            @RequestParam
            @NotBlank(message = "Status must not be empty")
            String status) {

        Order.OrderStatus orderStatus = parseStatus(status);

        log.info("Updating order {} status to {}", id, orderStatus);

        OrderResponse response = orderService.updateOrderStatus(id, orderStatus);

        return ResponseEntity.ok(response);
    }

    private Order.OrderStatus parseStatus(String status) {
        try {
            return Order.OrderStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid order status: " + status);
        }
    }
}