package com.moviebooking.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.time.LocalDateTime;

@Service
public class RefreshTokenService {

    private final SecureRandom secureRandom;
    private final long refreshExpirationMs;

    public RefreshTokenService(
            @Value("${app.jwt.refresh-expiration-ms}")
            long refreshExpirationMs
    ) {
        this.secureRandom = new SecureRandom();
        this.refreshExpirationMs = refreshExpirationMs;
    }

    // Generate a cryptographically secure random refresh token.
    public String generateRefreshToken() {

        byte[] randomBytes = new byte[64];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    // Generate SHA-256 hash of the refresh token.
    public String hashToken(String token) {

        try {
            MessageDigest messageDigest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = messageDigest.digest(
                    token.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (java.security.NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    exception
            );
        }
    }

    // Calculate refresh-token expiration.
    public LocalDateTime calculateExpiration() {

        return LocalDateTime.now()
                .plusNanos(refreshExpirationMs * 1_000_000);
    }
}