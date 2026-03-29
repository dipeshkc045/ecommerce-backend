package com.codesphere.inventory_service.application.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddStockRequest {
    @NotNull
    private Long productId;

    @NotNull
    private Long warehouseId;

    @Min(1)
    private int quantity;
}
