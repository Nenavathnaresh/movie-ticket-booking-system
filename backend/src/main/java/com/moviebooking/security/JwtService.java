package com.moviebooking.security;

import com.moviebooking.persistence.entity.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long jwtExpirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long jwtExpirationMs
    ) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);

        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.jwtExpirationMs = jwtExpirationMs;
    }

    // Generate JWT for an authenticated user.
    public String generateToken(UserEntity user) {

        Date issuedAt = new Date();
        Date expiration = new Date(
                issuedAt.getTime() + jwtExpirationMs
        );
        String jti = UUID.randomUUID().toString();

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId().toString())
                .claim("role", user.getRole().name())
                .claim("tokenVersion", user.getTokenVersion())
                .id(jti)
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(signingKey)
                .compact();
    }

    // Extract email from JWT.
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Validate JWT against the current database user.
    public boolean isTokenValid(
            String token,
            UserEntity user
    ) {
        try {
            Claims claims = extractAllClaims(token);

            Integer tokenVersion =
                    claims.get("tokenVersion", Integer.class);

            return Objects.equals(claims.getSubject(), user.getEmail())
                    && tokenVersion != null
                    && tokenVersion == user.getTokenVersion()
                    && claims.getExpiration().after(new Date());

        } catch (io.jsonwebtoken.JwtException |
                 IllegalArgumentException exception) {

            return false;
        }
    }

    // Parse JWT and verify its signature.
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public UUID extractTokenId(String token) {
        Claims claims = extractAllClaims(token);
        return UUID.fromString(claims.getId());
    }

    public Date extractExpiration(String token) {
        return extractAllClaims(token).getExpiration();
    }
}