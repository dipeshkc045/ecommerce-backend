package com.codesphere.user_service.infrastructure.config.email;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import sendinblue.ApiClient;
import sendinblue.auth.ApiKeyAuth;

@Slf4j
@Getter
@Configuration
public class BrevoConfig {

    @Value("${app.brevo.api-key}")
    private String apiKey;

    @Value("${app.brevo.sender-email}")
    private String senderEmail;

    @Value("${app.brevo.sender-name}")
    private String senderName;

    public ApiClient getApiClient() {
        ApiClient apiClient = sendinblue.Configuration.getDefaultApiClient();
        
        // Set the API key for authentication
        ApiKeyAuth apiKeyAuth = (ApiKeyAuth) apiClient.getAuthentication("api-key");
        if (apiKeyAuth == null) {
            log.error("Failed to get ApiKeyAuth from Brevo API client");
            throw new IllegalStateException("Brevo API key authentication not available");
        }
        
        apiKeyAuth.setApiKey(apiKey);
        
        // Verify API key is set
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.error("Brevo API key is not configured. Please set app.brevo.api-key in application.yaml");
            throw new IllegalStateException("Brevo API key is not configured");
        }
        
        // Log configuration (without exposing full key)
        String maskedKey = apiKey.length() > 10 
            ? apiKey.substring(0, 4) + "..." + apiKey.substring(apiKey.length() - 4)
            : "***";
        log.info("Brevo API client configured with API key: {}", maskedKey);
        log.info("Brevo sender email: {}, sender name: {}", senderEmail, senderName);
        
        return apiClient;
    }
}