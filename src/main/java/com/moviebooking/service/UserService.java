package com.moviebooking.service;

import com.moviebooking.dto.UserRequest;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.UserEntity;
import com.moviebooking.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class UserService {

    private final UserJpaRepository userJpaRepository;

    public UserService(UserJpaRepository userJpaRepository) {
        if (userJpaRepository == null) {
            throw new IllegalArgumentException("User Repository can't be null");
        }
        this.userJpaRepository = userJpaRepository;
    }

    @Transactional
    public UserEntity registerUser(UserRequest userRequest) {

        if (userRequest == null) {
            throw new IllegalArgumentException("User request cannot be null");
        }

        String name = userRequest.getName().trim();
        String email = userRequest.getEmail().trim().toLowerCase(Locale.ROOT);
        String phoneNumber = userRequest.getPhoneNumber().trim();

        UserEntity user = new UserEntity(name, email, phoneNumber);

        boolean userAlreadyExists =
                userJpaRepository.existsByEmailIgnoreCase(email);

        if (userAlreadyExists) {
            throw new IllegalStateException("User already exists");
        }

        return userJpaRepository.save(user);
    }

    @Transactional(readOnly = true)
    public UserEntity getUserById(UUID userId) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID can't be null");
        }

        return userJpaRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID " + userId
                        ));
    }

    @Transactional(readOnly = true)
    public UserEntity getUserByEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email can't be null or blank");
        }

        return userJpaRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with email " + email
                        ));
    }

    @Transactional(readOnly = true)
    public List<UserEntity> getAllUsers() {
        return userJpaRepository.findAll();
    }
}