package com.codesphere.user_service.presentation.controller.password;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.shared.constant.MessageKeys;
import com.codesphere.user_service.application.dto.request.password.ForgotPasswordRequest;
import com.codesphere.user_service.application.dto.request.password.PasswordChangeRequest;
import com.codesphere.user_service.application.dto.request.password.PasswordResetRequest;
import com.codesphere.user_service.application.service.password.PasswordManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for password management operations.
 * Handles password change, forgot password, and password reset.
 * 
 * @author CodeSphere Team
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/api/password")
@RequiredArgsConstructor
@Tag(name = "Password", description = "Password management APIs for changing, resetting, and recovering passwords")
public class PasswordController {
    private final PasswordManagementService passwordManagementService;

    /**
     * Changes the password for the authenticated user.
     * 
     * @param jwt JWT token from authentication
     * @param request Password change request containing old and new password
     * @return Success response
     */
    @PostMapping("/change")
    @Operation(
            summary = "Change password",
            description = "Changes the password for the authenticated user. Requires the current password for verification."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = MessageKeys.PASSWORD_CHANGED,
                    content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid password or validation failed",
                    content = @Content)
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<GlobalApiResponse<Void>> changePassword(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PasswordChangeRequest request) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        passwordManagementService.changePassword(userId, userType, request);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PASSWORD_CHANGED, null));
    }

    /**
     * Initiates password reset process.
     * Sends a password reset email to the user.
     * 
     * @param request Forgot password request containing email or phone
     * @return Success response
     */
    @PostMapping("/forgot")
    @Operation(
            summary = "Request password reset",
            description = "Initiates the password reset process by sending a reset email to the user."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = MessageKeys.PASSWORD_RESET_REQUESTED,
                    content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        passwordManagementService.requestPasswordReset(request);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PASSWORD_RESET_REQUESTED, null));
    }

    /**
     * Resets the password using a reset token.
     * 
     * @param request Password reset request containing reset token and new password
     * @return Success response
     */
    @PostMapping("/reset")
    @Operation(
            summary = "Reset password",
            description = "Resets the user's password using a valid reset token from the password reset email."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = MessageKeys.PASSWORD_RESET_SUCCESS,
                    content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid or expired reset token",
                    content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Void>> resetPassword(
            @Valid @RequestBody PasswordResetRequest request) {
        passwordManagementService.resetPassword(request);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.PASSWORD_RESET_SUCCESS, null));
    }
}

