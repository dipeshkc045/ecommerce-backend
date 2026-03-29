package com.codesphere.product.application.service;

import com.codesphere.product.application.dto.request.CreateCategoryRequest;
import com.codesphere.product.application.dto.response.CategoryResponse;

import java.util.List;

/**
 * Service interface for Category operations.
 * Follows Interface Segregation and Dependency Inversion Principles.
 */
public interface ICategoryService {

    /**
     * Get all categories
     * 
     * @return List of category responses
     */
    List<CategoryResponse> getAllCategories();

    /**
     * Get category by ID
     * 
     * @param id Category ID
     * @return Category response
     */
    CategoryResponse getCategoryById(Long id);

    /**
     * Create a new category
     * 
     * @param request Create category request
     * @return Created category response
     */
    CategoryResponse createCategory(CreateCategoryRequest request);

    /**
     * Update an existing category
     * 
     * @param id      Category ID
     * @param request Update category request
     * @return Updated category response
     */
    CategoryResponse updateCategory(Long id, CreateCategoryRequest request);

    /**
     * Delete a category
     * 
     * @param id Category ID
     */
    void deleteCategory(Long id);
}
