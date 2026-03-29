package com.codesphere.product.infrastructure.event.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreatedEvent {
    private Long id;
    private String name;
    private String sku;
    private BigDecimal price;
    private Long categoryId;
}
