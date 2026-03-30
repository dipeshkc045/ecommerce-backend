package com.codesphere.user_service.presentation.controller.oauth;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.shared.constant.MessageKeys;
import com.codesphere.user_service.application.dto.request.oauth.OAuthLoginRequest;
import com.codesphere.user_service.application.dto.response.auth.LoginResponse;
import com.codesphere.user_service.application.service.oauth.OAuthService;
import com.codesphere.user_service.shared.util.IpAddressExtractor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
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
@RequestMapping("/api/oauth")
@RequiredArgsConstructor
@Tag(name = "OAuth", description = "OAuth authentication APIs")
public class OAuthController {
    private final OAuthService oAuthService;
    private final IpAddressExtractor ipAddressExtractor;

    @PostMapping("/google/login")
    @Operation(summary = "Login with Google", description = "Authenticates user using Google OAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login successful", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = LoginResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid token", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<LoginResponse>> loginWithGoogle(
            @Valid @RequestBody OAuthLoginRequest request,
            HttpServletRequest httpRequest) {
        String ipAddress = ipAddressExtractor.extract(httpRequest);
        LoginResponse response = oAuthService.loginWithGoogle(request, ipAddress);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.OAUTH_GOOGLE_LOGIN_SUCCESS, response));
    }

    @PostMapping("/google/signup")
    @Operation(summary = "Sign up with Google", description = "Registers a new user using Google OAuth")
    public ResponseEntity<GlobalApiResponse<LoginResponse>> signupWithGoogle(
            @Valid @RequestBody OAuthLoginRequest request,
            HttpServletRequest httpRequest) {
        String ipAddress = ipAddressExtractor.extract(httpRequest);
        LoginResponse response = oAuthService.signupWithGoogle(request, ipAddress);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.OAUTH_GOOGLE_LOGIN_SUCCESS, response));
    }

    @PostMapping("/facebook/login")
    @Operation(summary = "Login with Facebook", description = "Authenticates user using Facebook OAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login successful", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = LoginResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid token", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<LoginResponse>> loginWithFacebook(
            @Valid @RequestBody OAuthLoginRequest request,
            HttpServletRequest httpRequest) {
        String ipAddress = ipAddressExtractor.extract(httpRequest);
        LoginResponse response = oAuthService.loginWithFacebook(request, ipAddress);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.OAUTH_FACEBOOK_LOGIN_SUCCESS, response));
    }

    @PostMapping("/apple/login")
    @Operation(summary = "Login with Apple", description = "Authenticates user using Apple OAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login successful", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = LoginResponse.class)) }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid token", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<LoginResponse>> loginWithApple(
            @Valid @RequestBody OAuthLoginRequest request,
            HttpServletRequest httpRequest) {
        String ipAddress = ipAddressExtractor.extract(httpRequest);
        LoginResponse response = oAuthService.loginWithApple(request, ipAddress);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.OAUTH_APPLE_LOGIN_SUCCESS, response));
    }

    @PostMapping("/link/{provider}")
    @Operation(summary = "Link OAuth account", description = "Links an OAuth account to the authenticated user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account linked successfully", content = {
                    @Content(mediaType = "application/json") }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Account already linked", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Void>> linkOAuthAccount(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String provider,
            @RequestParam String providerId) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        oAuthService.linkOAuthAccount(userId, userType, provider, providerId);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.OAUTH_ACCOUNT_LINKED, null));
    }

    @DeleteMapping("/unlink/{provider}")
    @Operation(summary = "Unlink OAuth account", description = "Unlinks an OAuth account from the authenticated user")
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account unlinked successfully", content = {
                    @Content(mediaType = "application/json") }),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Account not linked", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<Void>> unlinkOAuthAccount(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String provider) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String userType = jwt.getClaimAsString("userType");
        oAuthService.unlinkOAuthAccount(userId, userType, provider);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.OAUTH_ACCOUNT_UNLINKED, null));
    }
}
