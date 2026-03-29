package com.codesphere.product.service.impl;

import com.codesphere.product.application.dto.request.CreateProductRequest;
import com.codesphere.product.application.dto.response.ProductResponse;
import com.codesphere.product.infrastructure.event.producer.ProductEventProducer;
import com.codesphere.product.application.mapper.ProductMapper;
import com.codesphere.product.domain.product.Product;
import com.codesphere.product.domain.product.ProductStatus;
import com.codesphere.product.infrastructure.persistence.repository.CategoryRepository;
import com.codesphere.product.infrastructure.persistence.repository.ProductRepository;
import com.codesphere.product.application.service.IInventoryService;
import com.codesphere.product.application.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private IInventoryService inventoryService;

    @Mock
    private ProductEventProducer eventProducer;

    @Mock
    private ProductMapper mapper;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product product;
    private CreateProductRequest createRequest;
    private ProductResponse productResponse;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setSku("TEST-SKU");
        product.setPrice(new BigDecimal("99.99"));
        product.setStatus(ProductStatus.ACTIVE);

        createRequest = CreateProductRequest.builder()
                .name("Test Product")
                .sku("TEST-SKU")
                .price(new BigDecimal("99.99"))
                .initialStock(10)
                .build();

        productResponse = ProductResponse.builder()
                .id(1L)
                .name("Test Product")
                .sku("TEST-SKU")
                .price(new BigDecimal("99.99"))
                .status(ProductStatus.ACTIVE)
                .build();
    }

    @Test
    void createProduct_ShouldSaveProductAndInitializeInventory() {
        when(productRepository.findBySku(anyString())).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(mapper.toProductResponse(any(Product.class))).thenReturn(productResponse);

        ProductResponse result = productService.createProduct(createRequest);

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        verify(productRepository).save(any(Product.class));
        verify(inventoryService).initializeInventory(1L, 10);
        verify(eventProducer).sendProductCreatedEvent(any());
    }
}
