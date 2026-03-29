package com.codesphere.product.application.service.impl;

import com.codesphere.product.shared.constant.MessageKeys;
import com.codesphere.product.shared.exception.ConflictException;
import com.codesphere.product.shared.exception.ResourceNotFoundException;
import com.codesphere.product.application.dto.request.CreateProductRequest;
import com.codesphere.product.application.dto.request.UpdateProductRequest;
import com.codesphere.product.application.dto.response.ProductResponse;
import com.codesphere.product.infrastructure.event.producer.ProductEventProducer;
import com.codesphere.product.infrastructure.event.dto.ProductCreatedEvent;
import com.codesphere.product.application.mapper.ProductMapper;
import com.codesphere.product.domain.category.Category;
import com.codesphere.product.domain.product.Product;
import com.codesphere.product.domain.product.ProductStatus;
import com.codesphere.product.infrastructure.persistence.repository.CategoryRepository;
import com.codesphere.product.infrastructure.persistence.repository.ProductRepository;
import com.codesphere.product.application.service.IInventoryService;
import com.codesphere.product.application.service.IProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of IProductService.
 * Follows SOLID principles and uses simplified exception handling.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements IProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final IInventoryService inventoryService;
    private final ProductEventProducer eventProducer;
    private final ProductMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        log.debug("Fetching all products");
        return productRepository.findAll()
                .stream()
                .map(mapper::toProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        log.debug("Fetching product with id: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ERROR_PRODUCT_NOT_FOUND, id));
        return mapper.toProductResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        log.info("Creating product with SKU: {}", request.getSku());

        // Check if SKU already exists
        productRepository.findBySku(request.getSku()).ifPresent(existing -> {
            throw new ConflictException(MessageKeys.ERROR_PRODUCT_SKU_EXISTS, request.getSku());
        });

        // Build product entity
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setSku(request.getSku());
        product.setPrice(request.getPrice());
        product.setStatus(ProductStatus.ACTIVE);

        // Set category if provided
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ERROR_CATEGORY_NOT_FOUND,
                            request.getCategoryId()));
            product.setCategory(category);
        }

        // Save product
        Product savedProduct = productRepository.save(product);
        log.info("Product created with id: {}", savedProduct.getId());

        // Initialize inventory
        inventoryService.initializeInventory(savedProduct.getId(), request.getInitialStock());

        // Publish event
        ProductCreatedEvent event = new ProductCreatedEvent(
                savedProduct.getId(),
                savedProduct.getName(),
                savedProduct.getSku(),
                savedProduct.getPrice(),
                savedProduct.getCategory() != null ? savedProduct.getCategory().getId() : null);
        eventProducer.sendProductCreatedEvent(event);

        return mapper.toProductResponse(savedProduct);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
        log.info("Updating product with id: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ERROR_PRODUCT_NOT_FOUND, id));

        // Update fields
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());

        // Update category if provided
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ERROR_CATEGORY_NOT_FOUND,
                            request.getCategoryId()));
            product.setCategory(category);
        }

        Product updatedProduct = productRepository.save(product);
        log.info("Product updated successfully: {}", id);

        return mapper.toProductResponse(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        log.info("Deleting product with id: {}", id);

        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException(MessageKeys.ERROR_PRODUCT_NOT_FOUND, id);
        }

        productRepository.deleteById(id);
        log.info("Product deleted successfully: {}", id);
    }
}
