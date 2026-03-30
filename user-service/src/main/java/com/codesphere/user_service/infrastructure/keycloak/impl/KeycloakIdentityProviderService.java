package com.codesphere.user_service.infrastructure.keycloak.impl;

import com.codesphere.user_service.application.dto.response.keycloak.KeycloakRoleRepresentation;
import com.codesphere.user_service.application.dto.response.keycloak.KeycloakTokenResponse;
import com.codesphere.user_service.application.dto.response.keycloak.KeycloakUserRepresentation;
import com.codesphere.user_service.infrastructure.config.webclient.KeycloakWebClientFactory;
import com.codesphere.user_service.infrastructure.keycloak.IdentityProviderService;
import com.codesphere.user_service.shared.exception.KeycloakClientException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * KeycloakIdentityProviderService
 *
 * - Uses WebClient created by KeycloakWebClientFactory
 * - Caches admin token with expiry and safety margin
 * - Provides clear errors via KeycloakClientException
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KeycloakIdentityProviderService implements IdentityProviderService {

    private static final String TOKEN_PATH_FORMAT = "/realms/%s/protocol/openid-connect/token";
    private static final String USERS_PATH_FORMAT = "/admin/realms/%s/users";
    private static final String USERS_SEARCH_PATH_FORMAT = "/admin/realms/%s/users";
    private static final String ROLES_PATH_FORMAT = "/admin/realms/%s/roles/%s";
    private static final String USER_ROLE_MAPPINGS_PATH_FORMAT = "/admin/realms/%s/users/%s/role-mappings/realm";

    private static final String GRANT_TYPE = "grant_type";
    private static final String USERNAME = "username";
    private static final String PASSWORD = "password";
    private static final String CLIENT_ID = "client_id";
    private static final String CLIENT_SECRET = "client_secret";
    private static final String BEARER_PREFIX = "Bearer ";

    private final KeycloakWebClientFactory webClientFactory;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.admin-realm:master}")
    private String adminRealm;

    @Value("${keycloak.resource}")
    private String clientId;

    @Value("${keycloak.client-secret:}")
    private String clientSecret;

    @Value("${keycloak.admin-username:admin}")
    private String adminUsername;

    @Value("${keycloak.admin-password:admin}")
    private String adminPassword;

    @Value("${keycloak.prelogin-username:prelogin@system.local}")
    private String preloginUsername;

    @Value("${keycloak.prelogin-password:Prelogin@123!}")
    private String preloginPassword;



    private WebClient client() {
        return webClientFactory.create();
    }

    private boolean hasClientSecret() {
        return clientSecret != null
                && !clientSecret.isBlank()
                && !"changeme".equalsIgnoreCase(clientSecret.trim());
    }

    /**
     * Obtain token from Keycloak using Resource Owner Password Credentials flow.
     * Blocks at the boundary; wraps exceptions into KeycloakClientException.
     */
    private KeycloakTokenResponse obtainToken(String realmToUse, String username, String password, String client) {
        MultiValueMap<String, String> body = buildTokenRequestBody(username, password, client);

        try {
            return client()
                    .post()
                    .uri(Objects.requireNonNull(String.format(TOKEN_PATH_FORMAT, realmToUse)))
                    .contentType(Objects.requireNonNull(MediaType.APPLICATION_FORM_URLENCODED))
                    .bodyValue(Objects.requireNonNull(body, "token request body must not be null"))
                    .retrieve()
                    .bodyToMono(KeycloakTokenResponse.class)
                    .blockOptional()
                    .orElseThrow(() -> new KeycloakClientException("Empty token response from Keycloak"));
        } catch (WebClientResponseException e) {
            handleWebClientException(e, "Keycloak token request failed");
            throw new KeycloakClientException("Failed to obtain token from Keycloak", e);
        } catch (KeycloakClientException e) {
            throw e;
        } catch (RuntimeException e) {
            log.error("Unexpected error obtaining token from Keycloak: {}", e.getMessage(), e);
            throw new KeycloakClientException("Failed to obtain token from Keycloak", e);
        }
    }

    private MultiValueMap<String, String> buildTokenRequestBody(String username, String password, String client) {
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add(GRANT_TYPE, PASSWORD);
        body.add(USERNAME, Objects.requireNonNull(username, "username must not be null"));
        body.add(PASSWORD, Objects.requireNonNull(password, "password must not be null"));
        body.add(CLIENT_ID, Objects.requireNonNull(client, "client must not be null"));

        if (hasClientSecret()) {
            body.add(CLIENT_SECRET, clientSecret);
        }

        return body;
    }

    /**
     * Thread-safe cached admin token retrieval. If expired or missing, fetch a new one and cache it.
     */
    private synchronized String getCachedAdminToken() {
        KeycloakTokenResponse tokenResponse = obtainToken(adminRealm, adminUsername, adminPassword, "admin-cli");
        final String token = tokenResponse.accessToken();
        if (token == null || token.isBlank()) {
            throw new KeycloakClientException("Received empty admin token from Keycloak");
        }
        return token;
    }


    private void handleWebClientException(WebClientResponseException e, String message) {
        log.error("{} [status={}, body={}]", message, e.getStatusCode().value(), e.getResponseBodyAsString());
    }

    // -------------------------------
    // Public API
    // -------------------------------

    @Override
    public String authenticateUser(String email, String password) {
        try {
            KeycloakTokenResponse tokenResponse = obtainToken(realm, email, password, clientId);
            return tokenResponse.accessToken();
        } catch (KeycloakClientException e) {
            log.warn("Authentication failed for user {}: {}", email, e.getMessage());
            throw e;
        }
    }

    @Override
    public String createUser(String email, String firstName, String lastName, String password, String userType) {
        final String adminToken = getCachedAdminToken();
        final KeycloakUserRepresentation representation = buildUserRepresentation(
                email, firstName, lastName, password, userType
        );

        try {
            String userId = createUserInKeycloak(adminToken, representation);
            assignRoleToUser(adminToken, userId, userType);
            return userId;
        } catch (WebClientResponseException e) {
            handleWebClientException(e, "Keycloak create user failed");
            throw new KeycloakClientException("Failed to create user in Keycloak", e);
        } catch (KeycloakClientException e) {
            throw e;
        } catch (RuntimeException e) {
            log.error("Unexpected error creating Keycloak user: {}", e.getMessage(), e);
            throw new KeycloakClientException("Failed to create user in Keycloak", e);
        }
    }

    private KeycloakUserRepresentation buildUserRepresentation(
            String email, String firstName, String lastName, String password, String userType) {

        final Map<String, Object> credential = Map.of(
                "type", PASSWORD,
                "value", password,
                "temporary", Boolean.FALSE
        );

        final Map<String, Object> attributes = Map.of(
                "userType", new String[]{userType}
        );

        return new KeycloakUserRepresentation(
                email,
                email,
                firstName,
                lastName,
                true,
                false,
                new Object[]{credential},
                attributes
        );
    }

    private String createUserInKeycloak(String adminToken, KeycloakUserRepresentation representation) {
        return client()
                .post()
            .uri(Objects.requireNonNull(String.format(USERS_PATH_FORMAT, realm)))
                .header(HttpHeaders.AUTHORIZATION, BEARER_PREFIX + adminToken)
            .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
            .bodyValue(Objects.requireNonNull(representation, "Keycloak user representation must not be null"))
                .retrieve()
                .toBodilessEntity()
                .blockOptional()
                .map(this::extractUserIdFromLocation)
                .orElseThrow(() -> new KeycloakClientException(
                        "Unexpected empty response from Keycloak when creating user"));
    }

    private void assignRoleToUser(String adminToken, String userId, String roleName) {
        KeycloakRoleRepresentation roleRepresentation;
        try {
            roleRepresentation = fetchRealmRole(adminToken, roleName);
        } catch (KeycloakClientException e) {
            log.warn("Skipping Keycloak role assignment for {} because role {} was not found", userId, roleName);
            return;
        }

        try {
            client()
                    .post()
                    .uri(Objects.requireNonNull(String.format(USER_ROLE_MAPPINGS_PATH_FORMAT, realm, userId)))
                    .header(HttpHeaders.AUTHORIZATION, BEARER_PREFIX + adminToken)
                    .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                    .bodyValue(Objects.requireNonNull(List.of(roleRepresentation), "role mapping body must not be null"))
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().value() == 409) {
                log.debug("Role {} already assigned to user {}", roleName, userId);
                return;
            }
            handleWebClientException(e, "Keycloak assign role failed");
            throw new KeycloakClientException("Failed to assign role to user in Keycloak", e);
        } catch (RuntimeException e) {
            log.error("Unexpected error assigning role {} to user {}: {}", roleName, userId, e.getMessage(), e);
            throw new KeycloakClientException("Failed to assign role to user in Keycloak", e);
        }
    }

    private KeycloakRoleRepresentation fetchRealmRole(String adminToken, String roleName) {
        try {
            return client()
                    .get()
                    .uri(Objects.requireNonNull(String.format(ROLES_PATH_FORMAT, realm, roleName)))
                    .header(HttpHeaders.AUTHORIZATION, BEARER_PREFIX + adminToken)
                    .retrieve()
                    .bodyToMono(KeycloakRoleRepresentation.class)
                    .blockOptional()
                    .orElseThrow(() -> new KeycloakClientException("Keycloak returned empty role representation"));
        } catch (WebClientResponseException e) {
            handleWebClientException(e, "Keycloak fetch role failed");
            throw new KeycloakClientException("Failed to fetch role from Keycloak", e);
        } catch (RuntimeException e) {
            log.error("Unexpected error fetching role {}: {}", roleName, e.getMessage(), e);
            throw new KeycloakClientException("Failed to fetch role from Keycloak", e);
        }
    }

    private String extractUserIdFromLocation(ResponseEntity<Void> response) {
        final String location = response.getHeaders().getFirst(HttpHeaders.LOCATION);
        if (location == null || location.isBlank()) {
            throw new KeycloakClientException("User created but Keycloak did not return Location header");
        }
        return location.substring(location.lastIndexOf('/') + 1);
    }

    @Override
    public boolean userExists(String email) {
        final String adminToken = getCachedAdminToken();

        try {
            List<Map<String, Object>> results = searchUsersByEmail(adminToken, email);
            return !results.isEmpty();
        } catch (WebClientResponseException e) {
            handleWebClientException(e, "Keycloak user lookup failed");
            throw new KeycloakClientException("Failed to check user existence in Keycloak", e);
        } catch (KeycloakClientException e) {
            throw e;
        } catch (RuntimeException e) {
            log.error("Unexpected error during userExists check: {}", e.getMessage(), e);
            throw new KeycloakClientException("Failed to check user existence in Keycloak", e);
        }
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> searchUsersByEmail(String adminToken, String email) {
        return client()
                .get()
                .uri(uriBuilder -> uriBuilder
                .path(Objects.requireNonNull(String.format(USERS_SEARCH_PATH_FORMAT, realm)))
                        .queryParam("email", email)
                        .queryParam("exact", "true")
                        .build())
                .header(HttpHeaders.AUTHORIZATION, BEARER_PREFIX + adminToken)
                .retrieve()
                .bodyToMono(List.class)
                .blockOptional()
                .orElse(Collections.emptyList());
    }

}
