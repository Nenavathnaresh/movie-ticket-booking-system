package com.moviebooking.controller;

import com.moviebooking.dto.*;
import com.moviebooking.mapper.UserMapper;
import com.moviebooking.persistence.entity.UserEntity;
import com.moviebooking.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.moviebooking.security.CustomUserDetails;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = Objects.requireNonNull(userService);
        this.userMapper = Objects.requireNonNull(userMapper);
    }

    @PostMapping("/users/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(
            @Valid @RequestBody UserRequest userRequest) {

        UserEntity registeredUser = userService.registerUser(userRequest);

        UserResponse userResponse = userMapper.toResponse(registeredUser);

        ApiResponse<UserResponse> response =
                ApiResponse.success("User registered successfully", userResponse);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @PathVariable UUID userId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {

        boolean isAdmin = currentUser.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin &&
                !currentUser.getUser().getId().equals(userId)) {
            throw new AccessDeniedException(
                    "You are not allowed to access this user's profile"
            );
        }

        UserEntity user = userService.getUserById(userId);

        UserResponse userResponse = userMapper.toResponse(user);

        ApiResponse<UserResponse> response =
                ApiResponse.success("User retrieved successfully", userResponse);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/users/profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserProfile(
            @Valid @RequestBody UserProfileUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        UserEntity updatedUser = userService.updateUserProfile(
                currentUser.getUser().getId(),
                request
        );

        UserResponse userResponse = userMapper.toResponse(updatedUser);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "User profile updated successfully",
                        userResponse
                )
        );
    }

    @PutMapping("/users/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        userService.changePassword(
                currentUser.getUser().getId(),
                request
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Password changed successfully",
                        null
                )
        );
    }
}