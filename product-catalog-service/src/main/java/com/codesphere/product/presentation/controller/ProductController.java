package com.codesphere.product.presentation.controller;

import com.codesphere.product.shared.constant.MessageKeys;
import com.codesphere.product.application.dto.common.GlobalApiResponse;
import com.codesphere.product.application.dto.request.CreateProductRequest;
import com.codesphere.product.application.dto.request.UpdateProductRequest;
import com.codesphere.product.application.dto.response.ProductResponse;
import com.codesphere.product.application.service.IProductService;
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
 * REST Controller for Product operations.
 * Follows RESTful conventions and returns consistent API responses.
 */
@Slf4j
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product management APIs - CRUD operations for products")
public class ProductController {

    private final IProductService productService;

    @GetMapping
    @Operation(summary = "Get all products", description = "Retrieves a list of all products in the catalog")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully retrieved products", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class)))
    })
    public ResponseEntity<GlobalApiResponse<List<ProductResponse>>> getAllProducts() {
        log.info("GET /api/products - Fetching all products");
        List<ProductResponse> products = productService.getAllProducts();
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PRODUCT_LIST_FETCHED, products));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieves a specific product by its unique identifier")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully retrieved product", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Product not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<ProductResponse>> getProductById(
            @Parameter(description = "Product ID", required = true) @PathVariable Long id) {
        log.info("GET /api/products/{} - Fetching product", id);
        ProductResponse product = productService.getProductById(id);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PRODUCT_FETCHED, product));
    }

    @PostMapping
    @Operation(summary = "Create new product", description = "Creates a new product in the catalog")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Product created successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Product with SKU already exists", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<ProductResponse>> createProduct(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Product creation request", required = true, content = @Content(schema = @Schema(implementation = CreateProductRequest.class))) @Valid @RequestBody CreateProductRequest request) {
        log.info("POST /api/products - Creating product with SKU: {}", request.getSku());
        ProductResponse product = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GlobalApiResponse.success(MessageKeys.PRODUCT_CREATED, product));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product", description = "Updates an existing product")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Product updated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Product not found", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<ProductResponse>> updateProduct(
            @Parameter(description = "Product ID", required = true) @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Product update request", required = true, content = @Content(schema = @Schema(implementation = UpdateProductRequest.class))) @Valid @RequestBody UpdateProductRequest request) {
        log.info("PUT /api/products/{} - Updating product", id);
        ProductResponse product = productService.updateProduct(id, request);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PRODUCT_UPDATED, product));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product", description = "Deletes a product from the catalog")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Product deleted successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Product not found", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Void>> deleteProduct(
            @Parameter(description = "Product ID", required = true) @PathVariable Long id) {
        log.info("DELETE /api/products/{} - Deleting product", id);
        productService.deleteProduct(id);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PRODUCT_DELETED, null));
    }
}
