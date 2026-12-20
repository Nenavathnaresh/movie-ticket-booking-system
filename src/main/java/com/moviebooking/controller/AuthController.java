
package com.moviebooking.controller;

import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.auth.LoginRequest;
import com.moviebooking.dto.auth.LoginResponse;
import com.moviebooking.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
}
