package com.codesphere.user_service.presentation.controller.address;

import com.codesphere.user_service.application.dto.request.address.AddressRequest;
import com.codesphere.user_service.application.dto.response.address.AddressResponse;
import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.shared.constant.MessageKeys;
import com.codesphere.user_service.application.service.address.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for address management operations.
 * Handles CRUD operations for user addresses.
 * 
 * @author CodeSphere Team
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
@Tag(name = "Address", description = "Address management APIs for managing user addresses")
public class AddressController {
    private final AddressService addressService;

    /**
     * Creates a new address for the authenticated user.
     * 
     * @param jwt JWT token from authentication
     * @param request Address creation request
     * @return Created address response
     */
    @PostMapping
    @Operation(summary = "Create address", description = "Creates a new address for the authenticated user")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = MessageKeys.ADDRESS_CREATED,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid input data",
                    content = @Content)
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<GlobalApiResponse<AddressResponse>> createAddress(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AddressRequest request) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        AddressResponse response = addressService.createAddress(userId, userType, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GlobalApiResponse.success(MessageKeys.ADDRESS_CREATED, response));
    }

    /**
     * Gets all addresses for the authenticated user.
     * 
     * @param jwt JWT token from authentication
     * @return List of user addresses
     */
    @GetMapping
    @Operation(summary = "Get user addresses", description = "Retrieves all addresses for the authenticated user")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Addresses retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GlobalApiResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<GlobalApiResponse<List<AddressResponse>>> getUserAddresses(
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        List<AddressResponse> addresses = addressService.getUserAddresses(userId, userType);
        return ResponseEntity.ok(GlobalApiResponse.success(addresses));
    }

    /**
     * Gets a specific address by ID.
     * 
     * @param jwt JWT token from authentication
     * @param addressId Address ID
     * @return Address response
     */
    @GetMapping("/{addressId}")
    @Operation(summary = "Get address by ID", description = "Retrieves a specific address by its ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Address retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Address not found",
                    content = @Content)
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<GlobalApiResponse<AddressResponse>> getAddress(
            @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "Address ID", required = true)
            @PathVariable UUID addressId) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        AddressResponse response = addressService.getAddressById(userId, userType, addressId);
        return ResponseEntity.ok(GlobalApiResponse.success(response));
    }

    /**
     * Updates an existing address.
     * 
     * @param jwt JWT token from authentication
     * @param addressId Address ID to update
     * @param request Address update request
     * @return Updated address response
     */
    @PutMapping("/{addressId}")
    @Operation(summary = "Update address", description = "Updates an existing address")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = MessageKeys.ADDRESS_UPDATED,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Address not found",
                    content = @Content)
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<GlobalApiResponse<AddressResponse>> updateAddress(
            @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "Address ID", required = true)
            @PathVariable UUID addressId,
            @Valid @RequestBody AddressRequest request) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        AddressResponse response = addressService.updateAddress(userId, userType, addressId, request);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.ADDRESS_UPDATED, response));
    }

    /**
     * Deletes an address.
     * 
     * @param jwt JWT token from authentication
     * @param addressId Address ID to delete
     * @return Success response
     */
    @DeleteMapping("/{addressId}")
    @Operation(summary = "Delete address", description = "Deletes an address by its ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = MessageKeys.ADDRESS_DELETED,
                    content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Address not found",
                    content = @Content)
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<GlobalApiResponse<Void>> deleteAddress(
            @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "Address ID", required = true)
            @PathVariable UUID addressId) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        addressService.deleteAddress(userId, userType, addressId);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.ADDRESS_DELETED, null));
    }

    /**
     * Sets an address as the default address.
     * 
     * @param jwt JWT token from authentication
     * @param addressId Address ID to set as default
     * @return Updated address response
     */
    @PutMapping("/{addressId}/default")
    @Operation(summary = "Set default address", description = "Sets an address as the default address for the user")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = MessageKeys.ADDRESS_UPDATED,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Address not found",
                    content = @Content)
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<GlobalApiResponse<AddressResponse>> setDefaultAddress(
            @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "Address ID", required = true)
            @PathVariable UUID addressId) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        AddressResponse response = addressService.setDefaultAddress(userId, userType, addressId);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.ADDRESS_UPDATED, response));
    }
}

