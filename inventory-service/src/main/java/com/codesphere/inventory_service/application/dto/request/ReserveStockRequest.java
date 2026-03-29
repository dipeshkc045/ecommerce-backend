package com.codesphere.inventory_service.application.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReserveStockRequest {
    @NotNull
    private Long productId;

    @NotNull
    private Long warehouseId;

    @Min(1)
    private int quantity;

    // Optional reservation reference id
    private String reservationRef;
}
