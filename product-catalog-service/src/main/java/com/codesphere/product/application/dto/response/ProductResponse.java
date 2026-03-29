package com.codesphere.product.application.dto.response;

import com.codesphere.product.domain.product.ProductStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response object containing product information")
public class ProductResponse {

    @Schema(description = "Unique product identifier", example = "1")
    private Long id;

    @Schema(description = "Product name", example = "Wireless Bluetooth Headphones")
    private String name;

    @Schema(description = "Detailed product description", example = "Premium wireless headphones with active noise cancellation")
    private String description;

    @Schema(description = "Stock Keeping Unit", example = "WBH-2024-001")
    private String sku;

    @Schema(description = "Product price in USD", example = "99.99")
    private BigDecimal price;

    @Schema(description = "Current product status", example = "ACTIVE")
    private ProductStatus status;

    @Schema(description = "Category information for this product")
    private CategoryResponse category;

    @Schema(description = "Timestamp when the product was created", example = "2024-01-15T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Timestamp when the product was last updated", example = "2024-01-20T14:45:00")
    private LocalDateTime updatedAt;
}
