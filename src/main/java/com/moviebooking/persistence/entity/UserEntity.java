package com.moviebooking.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    public UserEntity(String name, String email, String phoneNumber) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("User name can not be null or blank");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("User email can not be null or blank");
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Invalid email format");
        }

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("User phone number can not be null or blank");
        }

        this.name = name.trim();
        this.email = email.trim();
        this.phoneNumber = phoneNumber.trim();
    }
}