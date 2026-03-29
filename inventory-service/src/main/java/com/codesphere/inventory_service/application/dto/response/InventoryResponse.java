package com.codesphere.inventory_service.application.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InventoryResponse {
    private Long id;
    private Long productId;
    private Long warehouseId;
    private int quantity;
    private int reservedQuantity;
    private int availableQuantity;
    private LocalDateTime updatedAt;
}
