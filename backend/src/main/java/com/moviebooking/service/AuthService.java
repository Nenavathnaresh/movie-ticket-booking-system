package com.moviebooking.service;

import com.moviebooking.dto.auth.LoginRequest;
import com.moviebooking.dto.auth.LoginResponse;
import com.moviebooking.persistence.entity.RevokedAccessTokenEntity;
import com.moviebooking.persistence.entity.UserEntity;
import com.moviebooking.persistence.entity.RefreshTokenEntity;
import com.moviebooking.persistence.repository.RevokedAccessTokenRepository;
import com.moviebooking.persistence.repository.UserJpaRepository;
import com.moviebooking.persistence.repository.RefreshTokenRepository;
import com.moviebooking.security.JwtService;
import com.moviebooking.security.RefreshTokenService;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.moviebooking.dto.auth.RefreshTokenRequest;
import com.moviebooking.dto.auth.RefreshTokenResponse;
import org.springframework.web.server.ResponseStatusException;

import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private final UserJpaRepository userJpaRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final RevokedAccessTokenRepository revokedAccessTokenRepository;

    public AuthService(
            UserJpaRepository userJpaRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            RevokedAccessTokenRepository revokedAccessTokenRepository
    ) {
        this.userJpaRepository = userJpaRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.revokedAccessTokenRepository = revokedAccessTokenRepository;
    }

    @Transactional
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

        // Generate access token.
        String accessToken = jwtService.generateToken(user);

        // Generate raw refresh token.
        String rawRefreshToken =
                refreshTokenService.generateRefreshToken();

        // Hash refresh token before storing it.
        String refreshTokenHash =
                refreshTokenService.hashToken(rawRefreshToken);

        // Create refresh-token database record.
        RefreshTokenEntity refreshTokenEntity =
                new RefreshTokenEntity(
                        user,
                        refreshTokenHash,
                        refreshTokenService.calculateExpiration()
                );

        refreshTokenRepository.save(refreshTokenEntity);

        return new LoginResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                accessToken,
                "Bearer",
                rawRefreshToken
        );
    }

    @Transactional
    public RefreshTokenResponse refreshToken(
            RefreshTokenRequest request
    ) {

        // Hash the refresh token received from the client.
        String tokenHash = refreshTokenService.hashToken(
                request.getRefreshToken()
        );

        // Find and lock the refresh-token record.
        RefreshTokenEntity existingToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid refresh token"
                        )
                );

        // Reject previously revoked tokens.
        if (existingToken.isRevoked()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token has already been used or revoked"
            );
        }

        // Reject expired tokens.
        if (existingToken.isExpired()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token has expired"
            );
        }

        UserEntity user = existingToken.getUser();

        // Generate new access token.
        String newAccessToken = jwtService.generateToken(user);

        // Generate new refresh token.
        String newRawRefreshToken =
                refreshTokenService.generateRefreshToken();

        String newRefreshTokenHash =
                refreshTokenService.hashToken(newRawRefreshToken);

        // Revoke old token and record its replacement.
        existingToken.revoke(newRefreshTokenHash);

        // Save the replacement refresh-token record.
        RefreshTokenEntity newRefreshToken =
                new RefreshTokenEntity(
                        user,
                        newRefreshTokenHash,
                        refreshTokenService.calculateExpiration()
                );

        refreshTokenRepository.save(newRefreshToken);

        return new RefreshTokenResponse(
                newAccessToken,
                "Bearer",
                newRawRefreshToken
        );
    }


    @Transactional
    public void logout(String rawRefreshToken, String accessToken) {

        // 1. Revoke refresh token.
        String refreshTokenHash =
                refreshTokenService.hashToken(rawRefreshToken);

        refreshTokenRepository.findByTokenHashForUpdate(refreshTokenHash)
                .ifPresent(refreshToken -> {
                    if (!refreshToken.isRevoked()) {
                        refreshToken.revoke(null);
                    }
                });

        // 2. Extract information from the access token.
        String email = jwtService.extractUsername(accessToken);

        UUID jti = jwtService.extractTokenId(accessToken);

        Date expiration = jwtService.extractExpiration(accessToken);

        // 3. Find the user associated with this access token.
        UserEntity user = userJpaRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid access token"
                        )
                );

        // 4. Check whether the access token is already revoked.
        if (!revokedAccessTokenRepository.existsByJti(jti)) {

            // 5. Save revoked access token.
            RevokedAccessTokenEntity revokedToken =
                    new RevokedAccessTokenEntity(
                            jti,
                            user,
                            expiration.toInstant()
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDateTime()
                    );

            revokedAccessTokenRepository.save(revokedToken);
        }
    }

}