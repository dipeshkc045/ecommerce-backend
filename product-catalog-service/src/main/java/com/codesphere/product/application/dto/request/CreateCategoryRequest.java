package com.codesphere.product.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request object for creating a new product category")
public class CreateCategoryRequest {

    @Schema(description = "Category name", example = "Electronics", required = true)
    @NotBlank(message = "Category name is required")
    private String name;

    @Schema(description = "Category description", example = "Electronic devices and accessories")
    private String description;
}
