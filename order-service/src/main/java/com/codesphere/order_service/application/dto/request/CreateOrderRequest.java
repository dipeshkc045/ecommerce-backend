package com.codesphere.order_service.application.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Immutable DTO for order creation requests using modern record pattern.
 * Provides thread-safety and clean API design.
 */
public record CreateOrderRequest(
    @NotBlank(message = "User ID is required")
    String userId,

    @NotEmpty(message = "Order must contain at least one item")
    List<OrderItemRequest> items,

    @NotBlank(message = "Currency is required")
    String currency
) {
    public CreateOrderRequest {
        if (currency == null || currency.trim().isEmpty()) {
            currency = "USD";
        }
    }

    /**
     * Immutable order item record for clean data transfer.
     */
    public record OrderItemRequest(
        @NotBlank(message = "Product ID is required")
        String productId,

        @NotBlank(message = "Product name is required")
        String productName,

        @Min(value = 1, message = "Quantity must be at least 1")
        Integer quantity,

        @DecimalMin(value = "0.01", message = "Unit price must be greater than 0")
        BigDecimal unitPrice
    ) {
        /**
         * Calculates total price for this item.
         * @return total price (unitPrice * quantity)
         */
        public BigDecimal getTotalPrice() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    /**
     * Calculates total order amount.
     * @return sum of all item total prices
     */
    public BigDecimal getTotalAmount() {
        return items.stream()
            .map(OrderItemRequest::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}