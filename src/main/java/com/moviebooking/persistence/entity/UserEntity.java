
package com.moviebooking.persistence.entity;

import com.moviebooking.domain.enums.UserRole;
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

    @Column(name = "password_hash", length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Column(name = "token_version", nullable = false)
    private int tokenVersion = 0;

    public UserEntity(
            String name,
            String email,
            String phoneNumber,
            String passwordHash
    ) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "User name cannot be null or blank"
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "User email cannot be null or blank"
            );
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Invalid email format");
        }

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "User phone number cannot be null or blank"
            );
        }

        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "Password hash cannot be null or blank"
            );
        }

        this.name = name.trim();
        this.email = email.trim().toLowerCase();
        this.phoneNumber = phoneNumber.trim();
        this.passwordHash = passwordHash;
        this.role = UserRole.CUSTOMER;
    }

    public void updateProfile(String name, String phoneNumber) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be blank");
        }

        this.name = name.trim();
        this.phoneNumber = phoneNumber.trim();
    }

    public void changePassword(String newPasswordHash) {
        if (newPasswordHash == null || newPasswordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "New password hash cannot be blank"
            );
        }

        this.passwordHash = newPasswordHash;
    }

    public void incrementTokenVersion() {
        this.tokenVersion++;
    }
}
