package com.codesphere.user_service.application.dto.response.wishlist;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WishlistItemResponse {
    private UUID id;
    private UUID wishlistId;
    private UUID productId;
    private String productName;
    private String productImageUrl;
    private BigDecimal priceAtAdded;
    private BigDecimal currentPrice;
    private Boolean priceDropAlertEnabled;
    private Boolean backInStockAlertEnabled;
    private LocalDateTime priceDropAlertSentAt;
    private LocalDateTime backInStockAlertSentAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}