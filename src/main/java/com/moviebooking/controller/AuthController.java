
package com.moviebooking.controller;

import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.auth.*;
import com.moviebooking.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest loginRequest
    ) {

        LoginResponse loginResponse =
                authService.login(loginRequest);

        ApiResponse<LoginResponse> response =
                ApiResponse.success(
                        "Login successful",
                        loginResponse
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<RefreshTokenResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request
    ) {

        RefreshTokenResponse refreshResponse =
                authService.refreshToken(request);

        ApiResponse<RefreshTokenResponse> response =
                ApiResponse.success(
                        "Token refreshed successfully",
                        refreshResponse
                );

        return ResponseEntity.ok(response);
    }


    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody LogoutRequest request
    ) {

        // Extract access token from Bearer header.
        if (!authorizationHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid Authorization header"
            );
        }

        String accessToken = authorizationHeader.substring(7);

        authService.logout(
                request.getRefreshToken(),
                accessToken
        );

        return ResponseEntity.ok(
                ApiResponse.success("Logout successful", null)
        );
    }

}
