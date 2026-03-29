package com.codesphere.product_catalog.application.service;

import com.codesphere.product_catalog.application.dto.request.CreateProductRequest;
import com.codesphere.product_catalog.application.dto.response.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(CreateProductRequest request);

    ProductResponse getProductById(Long id);

    ProductResponse getProductBySku(String sku);

    List<ProductResponse> getAllProducts();

    List<ProductResponse> searchProducts(String query);

    ProductResponse updateProduct(Long id, CreateProductRequest request);

    void deleteProduct(Long id);

    boolean existsBySku(String sku);
}