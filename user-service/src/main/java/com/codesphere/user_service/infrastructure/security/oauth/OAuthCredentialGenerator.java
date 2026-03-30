package com.codesphere.user_service.infrastructure.security.oauth;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Generates deterministic but secure passwords for OAuth users.
 * This allows us to log them into Keycloak via ROPC without storing their cleartext password.
 */
@Slf4j
@Component
public class OAuthCredentialGenerator {

    private final String hmacSecret;
    private static final String ALGORITHM = "HmacSHA256";

    public OAuthCredentialGenerator(@Value("${app.oauth.hmac-secret}") String hmacSecret) {
        this.hmacSecret = hmacSecret;
    }

    public String generateDeterministicPassword(String email) {
        try {
            Mac sha256HMAC = Mac.getInstance(ALGORITHM);
            SecretKeySpec secretKey = new SecretKeySpec(hmacSecret.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            sha256HMAC.init(secretKey);

            byte[] hash = sha256HMAC.doFinal(email.toLowerCase().getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            log.error("Error generating deterministic password for {}: {}", email, e.getMessage());
            throw new RuntimeException("Credential generation failed", e);
        }
    }
}
