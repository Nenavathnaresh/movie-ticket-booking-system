package com.moviebooking.dto.auth;

public record RefreshTokenResponse(
        String token,
        String tokenType,
        String refreshToken
) {
}