package com.codesphere.user_service.application.dto.response.keycloak;

import java.util.Map;

public record KeycloakUserRepresentation(
        String username,
        String email,
        String firstName,
        String lastName,
        boolean enabled,
        boolean emailVerified,
        Object[] credentials,
        Map<String, Object> attributes
) {}
