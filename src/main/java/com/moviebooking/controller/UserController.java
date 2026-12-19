package com.moviebooking.controller;

import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.UserRequest;
import com.moviebooking.dto.UserResponse;
import com.moviebooking.mapper.UserMapper;
import com.moviebooking.persistence.entity.UserEntity;
import com.moviebooking.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
            @PathVariable UUID userId) {

        UserEntity user = userService.getUserById(userId);

        UserResponse userResponse = userMapper.toResponse(user);

        ApiResponse<UserResponse> response =
                ApiResponse.success("User retrieved successfully", userResponse);

        return ResponseEntity.ok(response);
    }
}