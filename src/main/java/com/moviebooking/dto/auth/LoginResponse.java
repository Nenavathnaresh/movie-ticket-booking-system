
package com.moviebooking.dto.auth;

import com.moviebooking.domain.enums.UserRole;

import java.util.UUID;

public class LoginResponse {

    private final UUID userId;
    private final String name;
    private final String email;
    private final UserRole role;
    private final String token;
    private final String tokenType;
    private final String refreshToken;

    public LoginResponse(
            UUID userId,
            String name,
            String email,
            UserRole role,
            String token,
            String tokenType,
            String refreshToken
    ) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
        this.token = token;
        this.tokenType = tokenType;
        this.refreshToken = refreshToken;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getRefreshToken() {
        return refreshToken;
    }
}
