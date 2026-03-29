package com.codesphere.product.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response object containing inventory information for a product")
public class InventoryResponse {

    @Schema(description = "Unique inventory identifier", example = "1")
    private Long id;

    @Schema(description = "Product ID associated with this inventory", example = "1")
    private Long productId;

    @Schema(description = "Total quantity in stock", example = "100")
    private Integer quantity;

    @Schema(description = "Quantity reserved for pending orders", example = "10")
    private Integer reservedQuantity;

    @Schema(description = "Available quantity for new orders (quantity - reservedQuantity)", example = "90")
    private Integer availableQuantity;

    @Schema(description = "Timestamp when inventory was last updated", example = "2024-01-20T16:30:00")
    private LocalDateTime updatedAt;
}
