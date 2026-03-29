package com.codesphere.inventory_service.application.service.impl;

import com.codesphere.event.common.inventory.StockReplenishedEvent;
import com.codesphere.event.common.inventory.StockReservedEvent;
import com.codesphere.inventory_service.application.dto.request.AddStockRequest;
import com.codesphere.inventory_service.application.dto.request.ReserveStockRequest;
import com.codesphere.inventory_service.application.dto.response.InventoryResponse;
import com.codesphere.inventory_service.application.mapper.InventoryMapper;
import com.codesphere.inventory_service.application.service.InventoryService;
import com.codesphere.inventory_service.domain.Inventory;
import com.codesphere.inventory_service.infrastructure.event.publisher.InventoryEventPublisher;
import com.codesphere.inventory_service.repository.InventoryRepository;
import com.codesphere.inventory_service.shared.constant.MessageKeys;
import com.codesphere.inventory_service.shared.exception.InsufficientStockException;
import com.codesphere.inventory_service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository repository;
    private final InventoryMapper mapper;
    private final InventoryEventPublisher eventPublisher;

    @Override
    public InventoryResponse getInventoryForProduct(Long productId) {
        List<Inventory> list = repository.findByProductId(productId);
        // For simplicity, aggregate total across warehouses
        int totalQty = list.stream().mapToInt(Inventory::getQuantity).sum();
        int totalReserved = list.stream().mapToInt(Inventory::getReservedQuantity).sum();
        InventoryResponse r = new InventoryResponse();
        r.setProductId(productId);
        r.setQuantity(totalQty);
        r.setReservedQuantity(totalReserved);
        r.setAvailableQuantity(totalQty - totalReserved);
        return r;
    }

    @Override
    @Transactional
    public InventoryResponse addStock(AddStockRequest request) {
        Inventory inv = repository.findFirstByProductIdAndWarehouseId(request.getProductId(), request.getWarehouseId());
        if (inv == null) {
            inv = new Inventory();
            inv.setProductId(request.getProductId());
            inv.setWarehouseId(request.getWarehouseId());
            inv.setQuantity(request.getQuantity());
            inv.setReservedQuantity(0);
        } else {
            inv.setQuantity(inv.getQuantity() + request.getQuantity());
        }
        Inventory saved = repository.save(inv);

        // Publish stock replenished event
        var event = StockReplenishedEvent.create(
                UUID.randomUUID().toString(),
                request.getProductId().toString(),
                request.getQuantity(),
                "warehouse-supplier",
                "PO-" + UUID.randomUUID().toString().substring(0, 8));
        eventPublisher.publish("stock-replenished", event);

        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public InventoryResponse reserveStock(ReserveStockRequest request) {
        Inventory inv = repository.findFirstByProductIdAndWarehouseId(request.getProductId(), request.getWarehouseId());
        if (inv == null) {
            throw new ResourceNotFoundException(MessageKeys.ERROR_INVENTORY_NOT_FOUND);
        }
        int available = inv.getQuantity() - inv.getReservedQuantity();
        if (request.getQuantity() > available) {
            throw new InsufficientStockException(MessageKeys.ERROR_INSUFFICIENT_STOCK);
        }
        inv.setReservedQuantity(inv.getReservedQuantity() + request.getQuantity());
        Inventory saved = repository.save(inv);

        // Publish stock reserved event
        String reservationId = "RES-" + UUID.randomUUID().toString().substring(0, 8);
        var event = StockReservedEvent.create(
                UUID.randomUUID().toString(),
                reservationId,
                request.getProductId().toString(),
                "ORDER-" + UUID.randomUUID().toString().substring(0, 8), // orderId placeholder
                request.getQuantity(),
                Instant.now().plusSeconds(3600) // expires in 1 hour
        );
        eventPublisher.publish("stock-reserved", event);

        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public InventoryResponse releaseReservation(Long productId, Long warehouseId, int quantity, String reservationRef) {
        Inventory inv = repository.findFirstByProductIdAndWarehouseId(productId, warehouseId);
        if (inv == null)
            throw new ResourceNotFoundException(MessageKeys.ERROR_INVENTORY_NOT_FOUND);
        inv.setReservedQuantity(Math.max(0, inv.getReservedQuantity() - quantity));
        Inventory saved = repository.save(inv);
        return mapper.toResponse(saved);
    }

    @Override
    public List<InventoryResponse> getInventoryByWarehouse(Long warehouseId) {
        return repository.findByWarehouseId(warehouseId).stream().map(mapper::toResponse).toList();
    }
}
