package com.codesphere.inventory_service.application.service;

import com.codesphere.inventory_service.application.dto.request.AddStockRequest;
import com.codesphere.inventory_service.application.dto.request.ReserveStockRequest;
import com.codesphere.inventory_service.application.dto.response.InventoryResponse;

import java.util.List;

public interface InventoryService {
    InventoryResponse getInventoryForProduct(Long productId);
    InventoryResponse addStock(AddStockRequest request);
    InventoryResponse reserveStock(ReserveStockRequest request);
    InventoryResponse releaseReservation(Long productId, Long warehouseId, int quantity, String reservationRef);
    List<InventoryResponse> getInventoryByWarehouse(Long warehouseId);
}
