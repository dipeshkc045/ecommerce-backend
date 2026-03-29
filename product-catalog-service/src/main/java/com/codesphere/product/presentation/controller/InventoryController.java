package com.codesphere.product.presentation.controller;

import com.codesphere.product.shared.constant.MessageKeys;
import com.codesphere.product.application.dto.common.GlobalApiResponse;
import com.codesphere.product.application.dto.request.AddStockRequest;
import com.codesphere.product.application.dto.response.InventoryResponse;
import com.codesphere.product.application.service.IInventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Inventory operations.
 * Follows RESTful conventions and returns consistent API responses.
 */
@Slf4j
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Inventory management APIs - Track and manage product stock levels")
public class InventoryController {

    private final IInventoryService inventoryService;

    @GetMapping("/{productId}")
    @Operation(summary = "Get inventory by product ID", description = "Retrieves inventory information for a specific product")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully retrieved inventory", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Inventory not found", content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<GlobalApiResponse<InventoryResponse>> getInventoryByProductId(
            @Parameter(description = "Product ID", required = true, example = "1") @PathVariable Long productId) {
        log.info("GET /api/inventory/{} - Fetching inventory", productId);
        InventoryResponse inventory = inventoryService.getInventoryByProductId(productId);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.INVENTORY_FETCHED, inventory));
    }

    @PostMapping("/{productId}/add")
    @Operation(summary = "Add stock", description = "Adds stock quantity to a product's inventory")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Stock added successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Product not found", content = @Content(mediaType = "application/json")),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input", content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<GlobalApiResponse<InventoryResponse>> addStock(
            @Parameter(description = "Product ID", required = true, example = "1") @PathVariable Long productId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Stock addition request", required = true, content = @Content(schema = @Schema(implementation = AddStockRequest.class))) @Valid @RequestBody AddStockRequest request) {
        log.info("POST /api/inventory/{}/add - Adding stock: {}", productId, request.getQuantity());
        InventoryResponse inventory = inventoryService.addStock(productId, request.getQuantity());
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.INVENTORY_STOCK_ADDED, inventory));
    }
}
