
package com.moviebooking.service;

import com.moviebooking.dto.ChangePasswordRequest;
import com.moviebooking.dto.UserRequest;
import com.moviebooking.domain.enums.UserRole;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.UserEntity;
import com.moviebooking.persistence.repository.RefreshTokenRepository;
import com.moviebooking.persistence.repository.UserJpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.moviebooking.dto.UserProfileUpdateRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class UserService {

    private final UserJpaRepository userJpaRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;

    public UserService(
            UserJpaRepository userJpaRepository,
            PasswordEncoder passwordEncoder,
            RefreshTokenRepository refreshTokenRepository
    ) {
        if (userJpaRepository == null) {
            throw new IllegalArgumentException(
                    "User Repository can't be null"
            );
        }

        if (passwordEncoder == null) {
            throw new IllegalArgumentException(
                    "Password Encoder can't be null"
            );
        }

        if (refreshTokenRepository == null) {
            throw new IllegalArgumentException(
                    "RefreshTokenRepository can't be null"
            );
        }

        this.userJpaRepository = userJpaRepository;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public UserEntity registerUser(UserRequest userRequest) {

        if (userRequest == null) {
            throw new IllegalArgumentException(
                    "User request cannot be null"
            );
        }

        String name = userRequest.getName().trim();
        String email = userRequest.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);
        String phoneNumber = userRequest.getPhoneNumber().trim();

        boolean userAlreadyExists =
                userJpaRepository.existsByEmailIgnoreCase(email);

        if (userAlreadyExists) {
            throw new IllegalStateException("User already exists");
        }

        // Encode the raw password using BCrypt.
        String passwordHash = passwordEncoder.encode(userRequest.getPassword());

        // Create the user with the encoded password.
        // UserEntity automatically assigns CUSTOMER role.
        UserEntity user = new UserEntity(
                name,
                email,
                phoneNumber,
                passwordHash
        );

        return userJpaRepository.save(user);
    }

    @Transactional(readOnly = true)
    public UserEntity getUserById(UUID userId) {

        return userJpaRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + userId
                        )
                );
    }

    @Transactional(readOnly = true)
    public UserEntity getUserByEmail(String email) {

        return userJpaRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with email: " + email
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<UserEntity> getAllUsers() {
        return userJpaRepository.findAll();
    }

    @Transactional
    public UserEntity updateUserProfile(
            UUID userId,
            UserProfileUpdateRequest request
    ) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (request == null) {
            throw new IllegalArgumentException("Profile update request cannot be null");
        }

        UserEntity user = userJpaRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with ID: " + userId
                ));

        user.updateProfile(
                request.getName(),
                request.getPhoneNumber()
        );

        return user;
    }

    @Transactional
    public void changePassword(UUID userId,ChangePasswordRequest request) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }

        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new IllegalArgumentException(
                    "New password and confirm password do not match"
            );
        }

        if (request.getCurrentPassword().equals(request.getNewPassword())) {
            throw new IllegalArgumentException(
                    "New password must be different from current password"
            );
        }

        UserEntity user = userJpaRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with ID: " + userId
                ));

        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPasswordHash()
        )) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        String newPasswordHash =
                passwordEncoder.encode(request.getNewPassword());

        user.changePassword(newPasswordHash);
        // Invalidate all previously issued access tokens.
        user.incrementTokenVersion();
        // Revoke all active refresh-token sessions.
        refreshTokenRepository.revokeAllActiveTokens(
                user.getId(),
                LocalDateTime.now()
        );
    }
}
