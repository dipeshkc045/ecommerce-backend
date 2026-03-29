package com.codesphere.user_service.infrastructure.security.encoder;

public interface PasswordEncoder {
    String hash(String plainPassword);
    boolean verify(String plainPassword, String hashedPassword);
}

