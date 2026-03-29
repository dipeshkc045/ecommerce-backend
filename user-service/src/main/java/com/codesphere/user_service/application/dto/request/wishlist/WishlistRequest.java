package com.codesphere.user_service.application.dto.request.wishlist;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class WishlistRequest {
    @NotBlank(message = "Wishlist name is required")
    @Size(min = 1, max = 255)
    private String name;

    private String description;
    private Boolean isShared = false;
    private Boolean isDefault = false;
}

