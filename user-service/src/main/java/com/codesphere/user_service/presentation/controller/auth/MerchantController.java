package com.codesphere.user_service.presentation.controller.auth;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.shared.constant.MessageKeys;
import com.codesphere.user_service.application.dto.request.auth.LoginRequest;
import com.codesphere.user_service.application.dto.response.auth.LoginResponse;
import com.codesphere.user_service.application.dto.request.auth.MerchantRegistrationRequest;
import com.codesphere.user_service.application.dto.response.auth.RegistrationResponse;
import com.codesphere.user_service.application.service.auth.AuthenticationService;
import com.codesphere.user_service.application.service.auth.RegistrationService;
import com.codesphere.user_service.application.service.auth.impl.MerchantRegistrationService;
import com.codesphere.user_service.shared.util.IpAddressExtractor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for merchant management operations.
 * Handles merchant registration and authentication.
 * 
 * @author CodeSphere Team
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/api/merchants")
@Tag(name = "Merchant", description = "Merchant management APIs for registration and authentication")
public class MerchantController {
    private final RegistrationService<MerchantRegistrationRequest> registrationService;
    private final AuthenticationService authenticationService;
    private final IpAddressExtractor ipAddressExtractor;

    public MerchantController(
            MerchantRegistrationService merchantRegistrationService,
            IpAddressExtractor ipAddressExtractor) {
        this.registrationService = merchantRegistrationService;
        this.authenticationService = merchantRegistrationService;
        this.ipAddressExtractor = ipAddressExtractor;
    }


    @PostMapping("/register")
    @Operation(
            summary = "Register a new merchant",
            description = "Creates a new merchant account in the system. The merchant is created in both the database and Keycloak identity provider."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = MessageKeys.AUTH_REGISTER_SUCCESS,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid input data or validation failed",
                    content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Merchant already exists with the provided email or phone",
                    content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<RegistrationResponse>> register(
            @Valid @RequestBody MerchantRegistrationRequest request) {
        log.info("Merchant registration request for email: {}", request.email());
        RegistrationResponse response = registrationService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GlobalApiResponse.success(MessageKeys.AUTH_REGISTER_SUCCESS, response));
    }


    @PostMapping("/login")
    @Operation(
            summary = "Authenticate a merchant",
            description = "Authenticates a merchant using email/phone and password. Returns a JWT bearer token from Keycloak. " +
                    "Validates credentials in both the database and Keycloak identity provider."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = MessageKeys.AUTH_LOGIN_SUCCESS,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GlobalApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Invalid credentials or account is disabled",
                    content = @Content)
    })
    public ResponseEntity<GlobalApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        log.info("Merchant login request for: {}", request.emailOrPhone());
        String ipAddress = ipAddressExtractor.extract(httpRequest);
        return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.AUTH_LOGIN_SUCCESS, authenticationService.authenticate(
                request.emailOrPhone(),
                request.password(),
                ipAddress
        )));
    }
}

