package com.codesphere.user_service.infrastructure.keycloak;

public interface IdentityProviderService {
    String createUser(String email, String firstName, String lastName, String password, String userType);
    String authenticateUser(String email, String password);
    boolean userExists(String email);

}