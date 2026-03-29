package com.codesphere.product.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request object for creating a new product in the catalog")
public class CreateProductRequest {

    @Schema(description = "Product name", example = "Wireless Bluetooth Headphones", required = true)
    @NotBlank(message = "Product name is required")
    private String name;

    @Schema(description = "Detailed product description", example = "Premium wireless headphones with active noise cancellation and 30-hour battery life")
    private String description;

    @Schema(description = "Stock Keeping Unit - unique product identifier", example = "WBH-2024-001", required = true)
    @NotBlank(message = "SKU is required")
    private String sku;

    @Schema(description = "Product price in USD", example = "99.99", required = true, minimum = "0")
    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price must be positive")
    private BigDecimal price;

    @Schema(description = "Category ID to which this product belongs", example = "1")
    private Long categoryId;

    @Schema(description = "Initial stock quantity when creating the product", example = "100", required = true, minimum = "0")
    @NotNull(message = "Initial stock is required")
    @Min(value = 0, message = "Initial stock cannot be negative")
    private Integer initialStock;
}
