package com.codesphere.product.application.service.impl;

import com.codesphere.product.application.dto.response.InventoryResponse;
import com.codesphere.product.application.mapper.ProductMapper;
import com.codesphere.product.domain.inventory.Inventory;
import com.codesphere.product.infrastructure.event.producer.ProductEventProducer;
import com.codesphere.product.infrastructure.persistence.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
    void addStockShouldIncreaseQuantityAndPublishEvent() {
        when(inventoryRepository.findByProductId(1L)).thenReturn(Optional.of(inventory));
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(inventory);
        when(mapper.toInventoryResponse(any(Inventory.class))).thenReturn(inventoryResponse);

        InventoryResponse result = inventoryService.addStock(1L, 5);

        assertEquals(15, inventory.getQuantity());
        assertEquals(10, result.getAvailableQuantity());
        verify(inventoryRepository).save(inventory);
        verify(eventProducer).sendStockUpdatedEvent(any());
    }

    @Test
    void reserveStockShouldIncreaseReservedQuantityWhenStockIsSufficient() {
        when(inventoryRepository.findByProductId(1L)).thenReturn(Optional.of(inventory));

        inventoryService.reserveStock(1L, 5);

        assertEquals(5, inventory.getReservedQuantity());
        verify(inventoryRepository).save(inventory);
    }

    @Test
    void reserveStockShouldThrowExceptionWhenStockIsInsufficient() {
        when(inventoryRepository.findByProductId(1L)).thenReturn(Optional.of(inventory));

        assertThrows(Exception.class, () -> inventoryService.reserveStock(1L, 15));
    }
}
