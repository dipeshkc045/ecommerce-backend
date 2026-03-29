package com.codesphere.product.presentation.controller;

import com.codesphere.product.shared.constant.MessageKeys;
import com.codesphere.product.application.dto.common.GlobalApiResponse;
import com.codesphere.product.application.dto.request.CreateCategoryRequest;
import com.codesphere.product.application.dto.response.CategoryResponse;
import com.codesphere.product.application.service.ICategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Category operations.
 * Follows RESTful conventions and returns consistent API responses.
 */
@Slf4j
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Category management APIs - CRUD operations for product categories")
public class CategoryController {

    private final ICategoryService categoryService;

    @GetMapping
    @Operation(summary = "Get all categories", description = "Retrieves a list of all product categories")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully retrieved categories", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class)))
    })
    public ResponseEntity<GlobalApiResponse<List<CategoryResponse>>> getAllCategories() {
        log.info("GET /api/categories - Fetching all categories");
        List<CategoryResponse> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.CATEGORY_LIST_FETCHED, categories));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID", description = "Retrieves a specific category by its unique identifier")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully retrieved category", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Category not found", content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<GlobalApiResponse<CategoryResponse>> getCategoryById(
            @Parameter(description = "Category ID", required = true, example = "1") @PathVariable Long id) {
        log.info("GET /api/categories/{} - Fetching category", id);
        CategoryResponse category = categoryService.getCategoryById(id);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.CATEGORY_FETCHED, category));
    }

    @PostMapping
    @Operation(summary = "Create category", description = "Creates a new product category")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Category created successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input", content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<GlobalApiResponse<CategoryResponse>> createCategory(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Category creation request", required = true, content = @Content(schema = @Schema(implementation = CreateCategoryRequest.class))) @Valid @RequestBody CreateCategoryRequest request) {
        log.info("POST /api/categories - Creating category: {}", request.getName());
        CategoryResponse category = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GlobalApiResponse.success(MessageKeys.CATEGORY_CREATED, category));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update category", description = "Updates an existing category")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Category updated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Category not found", content = @Content(mediaType = "application/json")),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input", content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<GlobalApiResponse<CategoryResponse>> updateCategory(
            @Parameter(description = "Category ID", required = true, example = "1") @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Category update request", required = true, content = @Content(schema = @Schema(implementation = CreateCategoryRequest.class))) @Valid @RequestBody CreateCategoryRequest request) {
        log.info("PUT /api/categories/{} - Updating category", id);
        CategoryResponse category = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.CATEGORY_UPDATED, category));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete category", description = "Deletes a category by its ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Category deleted successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Category not found", content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<GlobalApiResponse<Void>> deleteCategory(
            @Parameter(description = "Category ID", required = true, example = "1") @PathVariable Long id) {
        log.info("DELETE /api/categories/{} - Deleting category", id);
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.CATEGORY_DELETED, null));
    }
}
