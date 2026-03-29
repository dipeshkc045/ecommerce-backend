package com.codesphere.product.application.service.impl;

import com.codesphere.product.shared.constant.MessageKeys;
import com.codesphere.product.shared.exception.InsufficientStockException;
import com.codesphere.product.shared.exception.ResourceNotFoundException;
import com.codesphere.product.application.dto.response.InventoryResponse;
import com.codesphere.product.infrastructure.event.producer.ProductEventProducer;
import com.codesphere.product.infrastructure.event.dto.StockUpdatedEvent;
import com.codesphere.product.application.mapper.ProductMapper;
import com.codesphere.product.domain.inventory.Inventory;
import com.codesphere.product.infrastructure.persistence.repository.InventoryRepository;
import com.codesphere.product.application.service.IInventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of IInventoryService.
 * Follows SOLID principles and uses simplified exception handling.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements IInventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductEventProducer eventProducer;
    private final ProductMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryByProductId(Long productId) {
        log.debug("Fetching inventory for product id: {}", productId);
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ERROR_INVENTORY_NOT_FOUND, productId));
        return mapper.toInventoryResponse(inventory);
    }

    @Override
    @Transactional
    public InventoryResponse initializeInventory(Long productId, Integer initialQuantity) {
        log.info("Initializing inventory for product id: {} with quantity: {}", productId, initialQuantity);

        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        inventory.setQuantity(initialQuantity);
        inventory.setReservedQuantity(0);

        Inventory savedInventory = inventoryRepository.save(inventory);
        log.info("Inventory initialized for product: {}", productId);

        return mapper.toInventoryResponse(savedInventory);
    }

    @Override
    @Transactional
    public InventoryResponse addStock(Long productId, Integer quantity) {
        log.info("Adding stock for product id: {}, quantity: {}", productId, quantity);

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ERROR_INVENTORY_NOT_FOUND, productId));

        inventory.setQuantity(inventory.getQuantity() + quantity);
        Inventory updatedInventory = inventoryRepository.save(inventory);

        // Publish stock updated event
        eventProducer.sendStockUpdatedEvent(new StockUpdatedEvent(productId, updatedInventory.getQuantity()));
        log.info("Stock added successfully for product: {}", productId);

        return mapper.toInventoryResponse(updatedInventory);
    }

    @Override
    @Transactional
    public void reserveStock(Long productId, Integer quantity) {
        log.info("Reserving stock for product id: {}, quantity: {}", productId, quantity);

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ERROR_INVENTORY_NOT_FOUND, productId));

        int availableQuantity = inventory.getQuantity() - inventory.getReservedQuantity();

        if (availableQuantity < quantity) {
            throw new InsufficientStockException(MessageKeys.ERROR_INVENTORY_INSUFFICIENT_STOCK,
                    productId, quantity, availableQuantity);
        }

        inventory.setReservedQuantity(inventory.getReservedQuantity() + quantity);
        inventoryRepository.save(inventory);
        log.info("Stock reserved successfully for product: {}", productId);
    }

    @Override
    @Transactional
    public void releaseStock(Long productId, Integer quantity) {
        log.info("Releasing reserved stock for product id: {}, quantity: {}", productId, quantity);

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ERROR_INVENTORY_NOT_FOUND, productId));

        inventory.setReservedQuantity(Math.max(0, inventory.getReservedQuantity() - quantity));
        inventoryRepository.save(inventory);
        log.info("Reserved stock released successfully for product: {}", productId);
    }
}
