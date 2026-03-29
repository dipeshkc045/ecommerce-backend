package com.codesphere.user_service.presentation.controller.gdpr;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.shared.constant.MessageKeys;
import com.codesphere.user_service.application.service.gdpr.GdprService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/gdpr")
@RequiredArgsConstructor
@Tag(name = "GDPR", description = "GDPR compliance APIs")
public class GdprController {
    private final GdprService gdprService;

    @GetMapping("/export")
    @Operation(summary = "Export user data", description = "Exports all user data in JSON format for GDPR compliance")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Data exported successfully", content = {
                    @Content(mediaType = "application/octet-stream") }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<byte[]> exportUserData(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        byte[] data = gdprService.exportUserData(userId, userType);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "user-data.json");

        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "Delete user data", description = "Permanently deletes all user data for GDPR compliance")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Data deleted successfully", content = {
                    @Content(mediaType = "application/json") }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Void>> deleteUserData(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        gdprService.deleteUserData(userId, userType);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.GDPR_DATA_DELETED, null));
    }

    @PutMapping("/consent")
    @Operation(summary = "Update data processing consent", description = "Updates the user's consent for data processing")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Consent updated successfully", content = {
                    @Content(mediaType = "application/json") }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid consent value", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Void>> updateConsent(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam boolean consent) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        gdprService.updateConsent(userId, userType, consent);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.GDPR_CONSENT_UPDATED, null));
    }

    @PutMapping("/cookie-consent")
    @Operation(summary = "Update cookie consent", description = "Updates the user's consent for cookie usage")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Cookie consent updated successfully", content = {
                    @Content(mediaType = "application/json") }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid consent value", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Void>> updateCookieConsent(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam boolean consent) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        gdprService.updateCookieConsent(userId, userType, consent);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.GDPR_COOKIE_CONSENT_UPDATED, null));
    }
}