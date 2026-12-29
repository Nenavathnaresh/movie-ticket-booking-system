package com.moviebooking.dto;

import java.util.UUID;

public class UserResponse {
    private final UUID userId;
    private final String name;
    private final String email;
    private final String phoneNumber;

    public UserResponse(UUID userId, String name, String email, String phoneNumber) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }
}
