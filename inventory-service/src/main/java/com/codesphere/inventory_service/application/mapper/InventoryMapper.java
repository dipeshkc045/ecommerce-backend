package com.codesphere.inventory_service.application.mapper;

import com.codesphere.inventory_service.application.dto.response.InventoryResponse;
import com.codesphere.inventory_service.domain.Inventory;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper {

    public InventoryResponse toResponse(Inventory inventory) {
        if (inventory == null) return null;
        InventoryResponse r = new InventoryResponse();
        r.setId(inventory.getId());
        r.setProductId(inventory.getProductId());
        r.setWarehouseId(inventory.getWarehouseId());
        r.setQuantity(inventory.getQuantity());
        r.setReservedQuantity(inventory.getReservedQuantity());
        r.setAvailableQuantity(inventory.getQuantity() - inventory.getReservedQuantity());
        r.setUpdatedAt(inventory.getUpdatedAt());
        return r;
    }
}
