
package com.moviebooking.persistence.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "revoked_access_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RevokedAccessTokenEntity {

    @Id
    @Column(name = "jti", nullable = false, unique = true)
    private UUID jti;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "revoked_at", nullable = false)
    private LocalDateTime revokedAt;

    public RevokedAccessTokenEntity(
            UUID jti,
            UserEntity user,
            LocalDateTime expiresAt
    ) {
        if (jti == null) {
            throw new IllegalArgumentException("Token ID is required");
        }

        if (user == null) {
            throw new IllegalArgumentException("User is required");
        }

        if (expiresAt == null || !expiresAt.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Token expiration must be in the future");
        }

        this.jti = jti;
        this.user = user;
        this.expiresAt = expiresAt;
        this.revokedAt = LocalDateTime.now();
    }
}
