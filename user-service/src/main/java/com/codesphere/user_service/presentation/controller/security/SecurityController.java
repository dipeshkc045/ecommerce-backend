package com.codesphere.user_service.presentation.controller.security;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.application.dto.response.security.LoginHistoryResponse;
import com.codesphere.user_service.application.dto.request.auth.LoginRequest;
import com.codesphere.user_service.application.dto.response.auth.LoginResponse;
import com.codesphere.user_service.application.dto.request.auth.PreLoginRequest;
import com.codesphere.user_service.application.dto.response.auth.PreLoginResponse;
import com.codesphere.user_service.application.dto.response.security.SecuritySessionResponse;
import com.codesphere.user_service.application.service.security.SecurityService;
import com.codesphere.user_service.shared.exception.BadRequestException;
import com.codesphere.user_service.shared.util.IpAddressExtractor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for security-related operations.
 * Handles pre-login token generation, authentication, session management, and
 * login history.
 * 
 * @author CodeSphere Team
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/api/security")
@RequiredArgsConstructor
@Tag(name = "Security", description = "Security management APIs for authentication, sessions, and login history")
public class SecurityController {
        private final SecurityService securityService;
        private final IpAddressExtractor ipAddressExtractor;

        /**
         * Generates a pre-login token for a user.
         * Validates that the user exists in both Keycloak and the database before
         * generating the token.
         * 
         * @param request Pre-login request containing email or phone
         * @return Pre-login response with token and expiration time
         */
        @PostMapping("/pre-login")
        @Operation(summary = "Generate pre-login token", description = "Generates a temporary pre-login token for a user. Validates user existence in both Keycloak and database. "
                        +
                        "The token expires in 5 minutes and can only be used once.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pre-login token generated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class))),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User not found in Keycloak or database", content = @Content)
        })
        public ResponseEntity<GlobalApiResponse<PreLoginResponse>> preLogin(
                        @Valid @RequestBody PreLoginRequest request) {
                log.info("Pre-login request for username: {}", request.username());
                PreLoginResponse response = securityService.initiatePreLogin(
                                request.username(),
                                request.password());
                return ResponseEntity.ok(GlobalApiResponse.success("Pre-login token generated successfully", response));
        }

        /**
         * Authenticates a user using pre-login token and credentials.
         * Validates the pre-login token, verifies password, and authenticates with
         * Keycloak.
         * Returns a bearer token for subsequent API calls.
         *
         * @param authorizationHeader Authorization header containing Bearer
         *                            <pre-login-token>
         * @param request             Login request containing email/phone and password
         * @param httpRequest         HTTP request for extracting IP address
         * @return Login response with bearer token
         */
        @PostMapping("/login")
        @Operation(summary = "Authenticate with pre-login token", description = "Authenticates a user using a pre-login token and credentials. "
                        +
                        "Validates the token, verifies password in database, and authenticates with Keycloak. " +
                        "Returns a bearer token for subsequent API calls.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login successful", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class))),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid credentials, expired token, or authentication failed", content = @Content)
        })
        public ResponseEntity<GlobalApiResponse<LoginResponse>> login(
                        @Parameter(description = "Authorization header containing Bearer <pre-login-token>", required = true) @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                        @Valid @RequestBody LoginRequest request,
                        HttpServletRequest httpRequest) {
                log.info("Login request for: {}", request.emailOrPhone());
                String ipAddress = ipAddressExtractor.extract(httpRequest);
                String preLoginToken = extractBearerToken(authorizationHeader);

                String accessToken = securityService.completeLoginWithPreToken(
                                preLoginToken,
                                request.emailOrPhone(),
                                request.password(),
                                ipAddress);

                LoginResponse response = new LoginResponse(
                                null, // userId
                                null, // email
                                null, // userType
                                accessToken,
                                null, // refreshToken
                                "Bearer",
                                3600L,
                                null, // requiresVerification
                                null // requiresKycVerification
                );

                return ResponseEntity.ok(GlobalApiResponse.success("Login successful", response));
        }

        /**
         * Gets all active sessions for the authenticated user.
         * 
         * @param jwt JWT token from authentication
         * @return List of active security sessions
         */
        @GetMapping("/sessions")
        @Operation(summary = "Get active sessions", description = "Retrieves all active security sessions for the authenticated user.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Active sessions retrieved successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class)))
        })
        @SecurityRequirement(name = "bearerAuth")
        public ResponseEntity<GlobalApiResponse<List<SecuritySessionResponse>>> getActiveSessions(
                        @AuthenticationPrincipal Jwt jwt) {
                UUID userId = UUID.fromString(jwt.getSubject());
                String userType = jwt.getClaimAsString("userType");
                List<SecuritySessionResponse> sessions = securityService.getActiveSessions(userId, userType);
                return ResponseEntity.ok(GlobalApiResponse.success(sessions));
        }

        /**
         * Revokes a specific security session.
         * 
         * @param jwt       JWT token from authentication
         * @param sessionId ID of the session to revoke
         * @return Success response
         */
        @DeleteMapping("/sessions/{sessionId}")
        @Operation(summary = "Revoke a session", description = "Revokes a specific security session by session ID.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Session revoked successfully", content = @Content),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Session not found", content = @Content)
        })
        @SecurityRequirement(name = "bearerAuth")
        public ResponseEntity<GlobalApiResponse<Void>> revokeSession(
                        @AuthenticationPrincipal Jwt jwt,
                        @Parameter(description = "Session ID to revoke", required = true) @PathVariable UUID sessionId) {
                UUID userId = UUID.fromString(jwt.getSubject());
                String userType = jwt.getClaimAsString("userType");
                securityService.revokeSession(userId, userType, sessionId);
                return ResponseEntity.ok(GlobalApiResponse.success("Session revoked successfully", null));
        }

        /**
         * Revokes all active sessions for the authenticated user.
         * 
         * @param jwt JWT token from authentication
         * @return Success response
         */
        @DeleteMapping("/sessions")
        @Operation(summary = "Revoke all sessions", description = "Revokes all active security sessions for the authenticated user.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "All sessions revoked successfully", content = @Content)
        })
        @SecurityRequirement(name = "bearerAuth")
        public ResponseEntity<GlobalApiResponse<Void>> revokeAllSessions(@AuthenticationPrincipal Jwt jwt) {
                UUID userId = UUID.fromString(jwt.getSubject());
                String userType = jwt.getClaimAsString("userType");
                securityService.revokeAllSessions(userId, userType);
                return ResponseEntity.ok(GlobalApiResponse.success("All sessions revoked successfully", null));
        }

        @GetMapping("/login-history")
        @Operation(summary = "Get login history", description = "Retrieves paginated login history for the authenticated user.")
        @ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login history retrieved successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class)))
        })
        @SecurityRequirement(name = "bearerAuth")
        public ResponseEntity<GlobalApiResponse<Page<LoginHistoryResponse>>> getLoginHistory(
                        @AuthenticationPrincipal Jwt jwt,
                        Pageable pageable) {
                UUID userId = UUID.fromString(jwt.getSubject());
                String userType = jwt.getClaimAsString("userType");
                Page<LoginHistoryResponse> history = securityService.getLoginHistory(userId, userType, pageable);
                return ResponseEntity.ok(GlobalApiResponse.success(history));
        }

        private String extractBearerToken(String authorizationHeader) {
                final String prefix = "Bearer ";
                if (authorizationHeader == null || !authorizationHeader.startsWith(prefix)) {
                        throw new BadRequestException("Authorization header with Bearer token is required");
                }
                String token = authorizationHeader.substring(prefix.length()).trim();
                if (token.isEmpty()) {
                        throw new BadRequestException("Bearer token must not be empty");
                }
                return token;
        }
}