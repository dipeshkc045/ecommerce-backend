package com.codesphere.user_service.presentation.controller.auth;

import com.codesphere.user_service.application.dto.common.GlobalApiResponse;
import com.codesphere.user_service.application.dto.request.auth.CustomerRegistrationRequest;
import com.codesphere.user_service.application.dto.request.auth.LoginRequest;
import com.codesphere.user_service.application.dto.response.auth.LoginResponse;
import com.codesphere.user_service.application.dto.response.auth.RegistrationResponse;
import com.codesphere.user_service.application.service.auth.AuthenticationService;
import com.codesphere.user_service.application.service.auth.RegistrationService;
import com.codesphere.user_service.application.service.auth.impl.CustomerRegistrationService;
import com.codesphere.user_service.shared.constant.MessageKeys;
import com.codesphere.user_service.shared.util.IpAddressExtractor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customer", description = "Customer management APIs")
public class CustomerController {
        private final RegistrationService<CustomerRegistrationRequest> registrationService;
        private final AuthenticationService authenticationService;
        private final IpAddressExtractor ipAddressExtractor;

        public CustomerController(
                        CustomerRegistrationService customerRegistrationService,
                        IpAddressExtractor ipAddressExtractor) {
                this.registrationService = customerRegistrationService;
                this.authenticationService = customerRegistrationService;
                this.ipAddressExtractor = ipAddressExtractor;
        }

        @PostMapping("/register")
        @Operation(summary = "Register a new customer", description = "Creates a new customer account in the system")
        @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Customer registered successfully", content = {
                                        @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class)) }),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Customer already exists", content = @Content)
        })
        public ResponseEntity<GlobalApiResponse<RegistrationResponse>> register(
                        @Valid @RequestBody CustomerRegistrationRequest request) {
                log.info("Customer registration request for email: {}", request.email());
                RegistrationResponse response = registrationService.register(request);
                return ResponseEntity.status(HttpStatus.CREATED)
                                .body(GlobalApiResponse.success(MessageKeys.AUTH_REGISTER_SUCCESS, response));
        }

        @PostMapping("/login")
        @Operation(summary = "Authenticate a customer", description = "Authenticates a customer and returns a JWT token")
        @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login successful", content = {
                                        @Content(mediaType = "application/json", schema = @Schema(implementation = GlobalApiResponse.class)) }),
                        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid credentials", content = @Content)
        })
        public ResponseEntity<GlobalApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request,
                        HttpServletRequest httpRequest) {
                log.info("Customer login request for: {}", request.emailOrPhone());
                String ipAddress = ipAddressExtractor.extract(httpRequest);
                return ResponseEntity.ok(GlobalApiResponse.success(MessageKeys.AUTH_LOGIN_SUCCESS, authenticationService
                                .authenticate(request.emailOrPhone(), request.password(), ipAddress)));
        }
}