package com.codesphere.product.application.service;

import com.codesphere.product.application.dto.response.InventoryResponse;

/**
 * Service interface for Inventory operations.
 * Follows Interface Segregation and Dependency Inversion Principles.
 */
public interface IInventoryService {

    /**
     * Get inventory by product ID
     * 
     * @param productId Product ID
     * @return Inventory response
     */
    InventoryResponse getInventoryByProductId(Long productId);

    /**
     * Initialize inventory for a product
     * 
     * @param productId       Product ID
     * @param initialQuantity Initial stock quantity
     * @return Inventory response
     */
    InventoryResponse initializeInventory(Long productId, Integer initialQuantity);

    /**
     * Add stock to inventory
     * 
     * @param productId Product ID
     * @param quantity  Quantity to add
     * @return Updated inventory response
     */
    InventoryResponse addStock(Long productId, Integer quantity);

    /**
     * Reserve stock from inventory
     * 
     * @param productId Product ID
     * @param quantity  Quantity to reserve
     */
    void reserveStock(Long productId, Integer quantity);

    /**
     * Release reserved stock
     * 
     * @param productId Product ID
     * @param quantity  Quantity to release
     */
    void releaseStock(Long productId, Integer quantity);
}
