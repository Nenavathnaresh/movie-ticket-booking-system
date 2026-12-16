package com.moviebooking.controller;

import com.moviebooking.domain.model.User;
import com.moviebooking.dto.UserRequest;
import com.moviebooking.dto.UserResponse;
import com.moviebooking.mapper.UserMapper;
import com.moviebooking.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        if (userService == null){
            throw new IllegalArgumentException("UserService cannot be null");
        }
        if (userMapper == null){
            throw new IllegalArgumentException("UserMapper cannot be null");
        }
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @PostMapping("/users/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody UserRequest userRequest){
        User user = new User(  userRequest.getName(),userRequest.getEmail(),userRequest.getPhoneNumber() );
        User registeredUser = userService.registerUser(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userMapper.toResponse(registeredUser));

    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID userId){
        User user = userService.getUserById(userId);
        return ResponseEntity.ok(userMapper.toResponse(user));
    }
}
