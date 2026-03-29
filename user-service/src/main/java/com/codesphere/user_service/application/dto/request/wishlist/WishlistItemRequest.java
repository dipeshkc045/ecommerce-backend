package com.codesphere.user_service.application.dto.request.wishlist;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class WishlistItemRequest {
    @NotNull(message = "Product ID is required")
    private UUID productId;

    private String productName;
    private String productImageUrl;
    private BigDecimal priceAtAdded;
    private BigDecimal currentPrice;
    private Boolean priceDropAlertEnabled = true;
    private Boolean backInStockAlertEnabled = true;
}