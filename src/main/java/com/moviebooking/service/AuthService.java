
package com.moviebooking.service;

import com.moviebooking.dto.auth.LoginRequest;
import com.moviebooking.dto.auth.LoginResponse;
import com.moviebooking.persistence.entity.UserEntity;
import com.moviebooking.persistence.repository.UserJpaRepository;
import com.moviebooking.security.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthService {

    private final UserJpaRepository userJpaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserJpaRepository userJpaRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userJpaRepository = userJpaRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest loginRequest) {

        String email = loginRequest.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        UserEntity user = userJpaRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email or password"
                        )
                );

        // Verify the raw password against the BCrypt hash.
        if (user.getPasswordHash() == null ||
                !passwordEncoder.matches(
                        loginRequest.getPassword(),
                        user.getPasswordHash()
                )) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // Generate JWT after successful authentication.
        String token = jwtService.generateToken(user);

        return new LoginResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                token,
                "Bearer"
        );
    }
}
