package com.codesphere.product.application.mapper;

import com.codesphere.product.application.dto.response.CategoryResponse;
import com.codesphere.product.application.dto.response.InventoryResponse;
import com.codesphere.product.application.dto.response.ProductResponse;
import com.codesphere.product.domain.category.Category;
import com.codesphere.product.domain.inventory.Inventory;
import com.codesphere.product.domain.product.Product;
import com.codesphere.product.infrastructure.util.NullAwareBeanUtilsBean;
import org.apache.commons.beanutils.BeanUtilsBean;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between entities and DTOs.
 * Uses a null-aware BeanUtilsBean to copy non-null properties.
 */
@Component
public class ProductMapper {

    private final BeanUtilsBean beanUtilsBean = new NullAwareBeanUtilsBean();

    public ProductResponse toProductResponse(Product product) {
        if (product == null) {
            return null;
        }

        ProductResponse response = new ProductResponse();
        try {
            beanUtilsBean.copyProperties(response, product);
        } catch (Exception e) {
            throw new RuntimeException("Failed to map Product to ProductResponse", e);
        }

        // Map nested category separately
        response.setCategory(toCategoryResponse(product.getCategory()));

        return response;
    }

    public CategoryResponse toCategoryResponse(Category category) {
        if (category == null) {
            return null;
        }

        CategoryResponse response = new CategoryResponse();
        try {
            beanUtilsBean.copyProperties(response, category);
        } catch (Exception e) {
            throw new RuntimeException("Failed to map Category to CategoryResponse", e);
        }

        return response;
    }

    public InventoryResponse toInventoryResponse(Inventory inventory) {
        if (inventory == null) {
            return null;
        }

        InventoryResponse response = new InventoryResponse();
        try {
            beanUtilsBean.copyProperties(response, inventory);
        } catch (Exception e) {
            throw new RuntimeException("Failed to map Inventory to InventoryResponse", e);
        }

        int availableQuantity = inventory.getQuantity() - inventory.getReservedQuantity();
        response.setAvailableQuantity(availableQuantity);

        return response;
    }
}
