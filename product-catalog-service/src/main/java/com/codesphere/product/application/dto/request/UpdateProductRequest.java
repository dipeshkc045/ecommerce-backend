package com.codesphere.product.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request object for updating an existing product")
public class UpdateProductRequest {

    @Schema(description = "Updated product name", example = "Wireless Bluetooth Headphones Pro", required = true)
    @NotBlank(message = "Product name is required")
    private String name;

    @Schema(description = "Updated product description", example = "Premium wireless headphones with enhanced active noise cancellation and 40-hour battery life")
    private String description;

    @Schema(description = "Updated product price in USD", example = "129.99", minimum = "0")
    @Min(value = 0, message = "Price must be positive")
    private BigDecimal price;

    @Schema(description = "Updated category ID", example = "2")
    private Long categoryId;
}
