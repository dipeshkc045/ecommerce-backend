package com.codesphere.product.application.service.impl;

import com.codesphere.product.shared.constant.MessageKeys;
import com.codesphere.product.shared.exception.ConflictException;
import com.codesphere.product.shared.exception.ResourceNotFoundException;
import com.codesphere.product.application.dto.request.CreateCategoryRequest;
import com.codesphere.product.application.dto.response.CategoryResponse;
import com.codesphere.product.application.mapper.ProductMapper;
import com.codesphere.product.domain.category.Category;
import com.codesphere.product.infrastructure.persistence.repository.CategoryRepository;
import com.codesphere.product.application.service.ICategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of ICategoryService.
 * Follows SOLID principles and uses simplified exception handling.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements ICategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        log.debug("Fetching all categories");
        return categoryRepository.findAll()
                .stream()
                .map(mapper::toCategoryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        log.debug("Fetching category with id: {}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ERROR_CATEGORY_NOT_FOUND, id));
        return mapper.toCategoryResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        log.info("Creating category with name: {}", request.getName());

        // Check if category name already exists
        categoryRepository.findByName(request.getName()).ifPresent(existing -> {
            throw new ConflictException(MessageKeys.ERROR_CATEGORY_NAME_EXISTS, request.getName());
        });

        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());

        Category savedCategory = categoryRepository.save(category);
        log.info("Category created with id: {}", savedCategory.getId());

        return mapper.toCategoryResponse(savedCategory);
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CreateCategoryRequest request) {
        log.info("Updating category with id: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ERROR_CATEGORY_NOT_FOUND, id));

        // Check if new name conflicts with existing category
        if (!category.getName().equals(request.getName())) {
            categoryRepository.findByName(request.getName()).ifPresent(existing -> {
                throw new ConflictException(MessageKeys.ERROR_CATEGORY_NAME_EXISTS, request.getName());
            });
        }

        category.setName(request.getName());
        category.setDescription(request.getDescription());

        Category updatedCategory = categoryRepository.save(category);
        log.info("Category updated successfully: {}", id);

        return mapper.toCategoryResponse(updatedCategory);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        log.info("Deleting category with id: {}", id);

        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException(MessageKeys.ERROR_CATEGORY_NOT_FOUND, id);
        }

        categoryRepository.deleteById(id);
        log.info("Category deleted successfully: {}", id);
    }
}
