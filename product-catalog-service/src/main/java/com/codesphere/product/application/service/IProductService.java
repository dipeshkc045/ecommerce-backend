package com.codesphere.product.application.service;

import com.codesphere.product.application.dto.request.CreateProductRequest;
import com.codesphere.product.application.dto.request.UpdateProductRequest;
import com.codesphere.product.application.dto.response.ProductResponse;

import java.util.List;

/**
 * Service interface for Product operations.
 * Follows Interface Segregation and Dependency Inversion Principles.
 */
public interface IProductService {

    /**
     * Get all products
     * 
     * @return List of product responses
     */
    List<ProductResponse> getAllProducts();

    /**
     * Get product by ID
     * 
     * @param id Product ID
     * @return Product response
     */
    ProductResponse getProductById(Long id);

    /**
     * Create a new product
     * 
     * @param request Create product request
     * @return Created product response
     */
    ProductResponse createProduct(CreateProductRequest request);

    /**
     * Update an existing product
     * 
     * @param id      Product ID
     * @param request Update product request
     * @return Updated product response
     */
    ProductResponse updateProduct(Long id, UpdateProductRequest request);

    /**
     * Delete a product
     * 
     * @param id Product ID
     */
    void deleteProduct(Long id);
}
