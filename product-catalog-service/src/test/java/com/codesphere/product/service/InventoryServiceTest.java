package com.codesphere.product.service.impl;

import com.codesphere.product.application.dto.response.InventoryResponse;
import com.codesphere.product.infrastructure.event.producer.ProductEventProducer;
import com.codesphere.product.application.mapper.ProductMapper;
import com.codesphere.product.domain.inventory.Inventory;
import com.codesphere.product.infrastructure.persistence.repository.InventoryRepository;
import com.codesphere.product.application.service.impl.InventoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private ProductEventProducer eventProducer;

    @Mock
    private ProductMapper mapper;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    private Inventory inventory;
    private InventoryResponse inventoryResponse;

    @BeforeEach
    void setUp() {
        inventory = new Inventory();
        inventory.setId(1L);
        inventory.setProductId(1L);
        inventory.setQuantity(10);
        inventory.setReservedQuantity(0);

        inventoryResponse = InventoryResponse.builder()
                .id(1L)
                .productId(1L)
                .quantity(10)
                .reservedQuantity(0)
                .availableQuantity(10)
                .build();
    }

    @Test
    void addStock_ShouldIncreaseQuantityAndPublishEvent() {
        when(inventoryRepository.findByProductId(1L)).thenReturn(Optional.of(inventory));
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(inventory);
        when(mapper.toInventoryResponse(any(Inventory.class))).thenReturn(inventoryResponse);

        InventoryResponse result = inventoryService.addStock(1L, 5);

        assertEquals(15, inventory.getQuantity());
        verify(inventoryRepository).save(inventory);
        verify(eventProducer).sendStockUpdatedEvent(any());
    }

    @Test
    void reserveStock_ShouldIncreaseReservedQuantity_WhenStockIsSufficient() {
        when(inventoryRepository.findByProductId(1L)).thenReturn(Optional.of(inventory));

        inventoryService.reserveStock(1L, 5);

        assertEquals(5, inventory.getReservedQuantity());
        verify(inventoryRepository).save(inventory);
    }

    @Test
    void reserveStock_ShouldThrowException_WhenStockIsInsufficient() {
        when(inventoryRepository.findByProductId(1L)).thenReturn(Optional.of(inventory));

        assertThrows(Exception.class, () -> inventoryService.reserveStock(1L, 15));
    }
}
