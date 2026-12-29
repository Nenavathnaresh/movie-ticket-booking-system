package com.moviebooking.domain.model;

import java.util.UUID;

public class User {
    private final UUID id;
    private final String name;
    private final String email;
    private final String phoneNumber;

    public User(String name, String email, String phoneNumber) {
        if (name == null || name.isBlank()){
            throw new IllegalArgumentException("User name can not be null or blank");
        }
        if (email == null || email.isBlank()){
            throw new IllegalArgumentException("User email can not be null or blank");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        if (phoneNumber == null || phoneNumber.isBlank()){
            throw new IllegalArgumentException("User phone number can not be null or blank");
        }
        this.id = UUID.randomUUID();
        this.name = name.trim();
        this.email = email.trim();
        this.phoneNumber = phoneNumber.trim();
    }

    public UUID getId() {
        return id;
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
