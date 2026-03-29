package com.codesphere.inventory_service.presentation.controller;

import com.codesphere.inventory_service.application.dto.request.AddStockRequest;
import com.codesphere.inventory_service.application.dto.request.ReserveStockRequest;
import com.codesphere.inventory_service.application.dto.response.InventoryResponse;
import com.codesphere.inventory_service.application.service.InventoryService;
import com.codesphere.inventory_service.application.dto.common.GlobalApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/{productId}")
    public ResponseEntity<GlobalApiResponse<InventoryResponse>> getInventory(@PathVariable Long productId) {
        InventoryResponse r = inventoryService.getInventoryForProduct(productId);
        return ResponseEntity.ok(GlobalApiResponse.success(r));
    }

    @PostMapping("/add")
    public ResponseEntity<GlobalApiResponse<InventoryResponse>> addStock(@Valid @RequestBody AddStockRequest request) {
        InventoryResponse r = inventoryService.addStock(request);
        return ResponseEntity.ok(GlobalApiResponse.success(r));
    }

    @PostMapping("/reserve")
    public ResponseEntity<GlobalApiResponse<InventoryResponse>> reserveStock(@Valid @RequestBody ReserveStockRequest request) {
        InventoryResponse r = inventoryService.reserveStock(request);
        return ResponseEntity.ok(GlobalApiResponse.success(r));
    }

    @PostMapping("/release")
    public ResponseEntity<GlobalApiResponse<InventoryResponse>> releaseReservation(
            @RequestParam Long productId,
            @RequestParam Long warehouseId,
            @RequestParam int quantity,
            @RequestParam(required = false) String reservationRef) {
        InventoryResponse r = inventoryService.releaseReservation(productId, warehouseId, quantity, reservationRef);
        return ResponseEntity.ok(GlobalApiResponse.success(r));
    }

    @GetMapping("/warehouse/{warehouseId}")
    public ResponseEntity<GlobalApiResponse<List<InventoryResponse>>> getByWarehouse(@PathVariable Long warehouseId) {
        List<InventoryResponse> list = inventoryService.getInventoryByWarehouse(warehouseId);
        return ResponseEntity.ok(GlobalApiResponse.success(list));
    }
}
