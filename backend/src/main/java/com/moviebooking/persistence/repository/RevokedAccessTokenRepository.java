
package com.moviebooking.persistence.repository;

import com.moviebooking.persistence.entity.RevokedAccessTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;

@Repository
public interface RevokedAccessTokenRepository
        extends JpaRepository<RevokedAccessTokenEntity, UUID> {

    boolean existsByJti(UUID jti);

    @Modifying
    @Query("""
    DELETE FROM RevokedAccessTokenEntity token
    WHERE token.expiresAt < :currentTime
""")
    int deleteExpiredTokens(
            @Param("currentTime") LocalDateTime currentTime
    );
}
