package com.moviebooking.persistence.repository;

import com.moviebooking.persistence.entity.RefreshTokenEntity;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository
        extends JpaRepository<RefreshTokenEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT rt
            FROM RefreshTokenEntity rt
            WHERE rt.tokenHash = :tokenHash
            """)
    Optional<RefreshTokenEntity> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );

    @Modifying
    @Query("""
        UPDATE RefreshTokenEntity rt
        SET rt.revokedAt = :revokedAt
        WHERE rt.user.id = :userId
          AND rt.revokedAt IS NULL
        """)
    int revokeAllActiveTokens(
            @Param("userId") UUID userId,
            @Param("revokedAt") LocalDateTime revokedAt
    );

    @Modifying
    @Query("""
    DELETE FROM RefreshTokenEntity rt
    WHERE rt.expiresAt < :currentTime
""")
    int deleteExpiredTokens(
            @Param("currentTime") LocalDateTime currentTime
    );
}