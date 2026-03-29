package com.codesphere.user_service.presentation.controller.mfa;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.shared.constant.MessageKeys;
import com.codesphere.user_service.application.dto.response.mfa.MfaSetupResponse;
import com.codesphere.user_service.application.dto.request.mfa.MfaVerifyRequest;
import com.codesphere.user_service.application.service.mfa.MfaService;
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

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/mfa")
@RequiredArgsConstructor
@Tag(name = "MFA", description = "Multi-Factor Authentication APIs")
public class MfaController {
    private final MfaService mfaService;

    @PostMapping("/setup")
    @Operation(summary = "Setup MFA", description = "Sets up multi-factor authentication for the user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "MFA setup successful", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = MfaSetupResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "MFA already enabled", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<MfaSetupResponse>> setupMfa(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        MfaSetupResponse response = mfaService.setupMfa(userId, userType);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.MFA_SETUP_SUCCESS, response));
    }

    @PostMapping("/verify")
    @Operation(summary = "Verify MFA code", description = "Verifies a multi-factor authentication code")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "MFA verification successful", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = Boolean.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid MFA code", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Boolean>> verifyMfa(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody MfaVerifyRequest request) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        boolean response = mfaService.verifyMfa(userId, userType, request);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.MFA_VERIFY_SUCCESS, response));
    }

    @PostMapping("/enable")
    @Operation(summary = "Enable MFA", description = "Enables multi-factor authentication for the user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "MFA enabled successfully", content = {
                    @Content(mediaType = "application/json") }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "MFA already enabled", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Void>> enableMfa(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        mfaService.enableMfa(userId, userType);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.MFA_ENABLED, null));
    }

    @PostMapping("/disable")
    @Operation(summary = "Disable MFA", description = "Disables multi-factor authentication for the user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "MFA disabled successfully", content = {
                    @Content(mediaType = "application/json") }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "MFA not enabled", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Void>> disableMfa(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        mfaService.disableMfa(userId, userType);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.MFA_DISABLED, null));
    }

    @PostMapping("/backup-codes")
    @Operation(summary = "Generate backup codes", description = "Generates backup codes for multi-factor authentication")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Backup codes generated successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = List.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "MFA not enabled", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<List<String>>> generateBackupCodes(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        List<String> response = mfaService.generateBackupCodes(userId, userType);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.MFA_BACKUP_CODES_GENERATED, response));
    }

    @PostMapping("/verify-backup")
    @Operation(summary = "Verify backup code", description = "Verifies a backup code for multi-factor authentication")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Backup code verified successfully", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = Boolean.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid backup code", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Boolean>> verifyBackupCode(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam String backupCode) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        boolean response = mfaService.verifyBackupCode(userId, userType, backupCode);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.MFA_BACKUP_CODE_VERIFIED, response));
    }
}