package com.codesphere.user_service.presentation.controller.profile;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.shared.constant.MessageKeys;
import com.codesphere.user_service.application.dto.response.profile.ProfileResponse;
import com.codesphere.user_service.application.dto.request.profile.ProfileUpdateRequest;
import com.codesphere.user_service.application.service.profile.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@Tag(name = "Profile", description = "User profile management APIs")
public class ProfileController {
        private final ProfileService profileService;

        @GetMapping
        @Operation(summary = "Get user profile", description = "Retrieves the profile information for the authenticated user")
        @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile retrieved successfully", content = {
                                        @Content(mediaType = "application/json", schema = @Schema(implementation = ProfileResponse.class)) }),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Profile not found", content = @Content)
        })
        public ResponseEntity<GlobalApiResponse<ProfileResponse>> getProfile(@AuthenticationPrincipal Jwt jwt) {
                UUID userId = UUID.fromString(jwt.getSubject());
                String userType = jwt.getClaimAsString("userType");
                ProfileResponse response = profileService.getProfile(userId, userType);
                return ResponseEntity.ok(GlobalApiResponse.success(response));
        }

        @PutMapping
        @Operation(summary = "Update user profile", description = "Updates the profile information for the authenticated user")
        @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = MessageKeys.PROFILE_UPDATED, content = {
                                        @Content(mediaType = "application/json", schema = @Schema(implementation = ProfileResponse.class)) }),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
        })
        public ResponseEntity<GlobalApiResponse<ProfileResponse>> updateProfile(
                        @AuthenticationPrincipal Jwt jwt,
                        @Valid @RequestBody ProfileUpdateRequest request) {
                UUID userId = UUID.fromString(jwt.getSubject());
                String userType = jwt.getClaimAsString("userType");
                ProfileResponse response = profileService.updateProfile(userId, userType, request);
                return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PROFILE_UPDATED, response));
        }

        @PutMapping("/picture")
        @Operation(summary = "Update profile picture", description = "Updates the profile picture URL for the authenticated user")
        @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = MessageKeys.PROFILE_UPDATED, content = {
                                        @Content(mediaType = "application/json") }),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid picture URL", content = @Content),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
        })
        public ResponseEntity<GlobalApiResponse<Void>> updateProfilePicture(
                        @AuthenticationPrincipal Jwt jwt,
                        @RequestParam String pictureUrl) {
                UUID userId = UUID.fromString(jwt.getSubject());
                String userType = jwt.getClaimAsString("userType");
                profileService.updateProfilePicture(userId, userType, pictureUrl);
                return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PROFILE_UPDATED, null));
        }

        @PostMapping("/deactivate")
        @Operation(summary = "Deactivate account", description = "Deactivates the authenticated user's account")
        @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = MessageKeys.USER_DELETED, content = {
                                        @Content(mediaType = "application/json") }),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
        })
        public ResponseEntity<GlobalApiResponse<Void>> deactivateAccount(
                        @AuthenticationPrincipal Jwt jwt,
                        @RequestParam(required = false) String reason) {
                UUID userId = UUID.fromString(jwt.getSubject());
                String userType = jwt.getClaimAsString("userType");
                profileService.deactivateAccount(userId, userType, reason);
                return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.USER_DELETED, null));
        }

        @DeleteMapping
        @Operation(summary = "Delete account", description = "Permanently deletes the authenticated user's account")
        @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = MessageKeys.USER_DELETED, content = {
                                        @Content(mediaType = "application/json") }),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
        })
        public ResponseEntity<GlobalApiResponse<Void>> deleteAccount(@AuthenticationPrincipal Jwt jwt) {
                UUID userId = UUID.fromString(jwt.getSubject());
                String userType = jwt.getClaimAsString("userType");
                profileService.deleteAccount(userId, userType);
                return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.USER_DELETED, null));
        }
}