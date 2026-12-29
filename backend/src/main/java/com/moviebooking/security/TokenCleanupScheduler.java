
package com.moviebooking.security;

import com.moviebooking.persistence.repository.RefreshTokenRepository;
import com.moviebooking.persistence.repository.RevokedAccessTokenRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class TokenCleanupScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(TokenCleanupScheduler.class);

    private final RefreshTokenRepository refreshTokenRepository;
    private final RevokedAccessTokenRepository revokedAccessTokenRepository;

    public TokenCleanupScheduler(
            RefreshTokenRepository refreshTokenRepository,
            RevokedAccessTokenRepository revokedAccessTokenRepository
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.revokedAccessTokenRepository = revokedAccessTokenRepository;
    }

    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanupExpiredTokens() {

        LocalDateTime currentTime = LocalDateTime.now();

        int deletedRefreshTokens =
                refreshTokenRepository.deleteExpiredTokens(currentTime);

        int deletedAccessTokens =
                revokedAccessTokenRepository.deleteExpiredTokens(currentTime);

        logger.info(
                "Expired token cleanup completed. Deleted refresh tokens: {}, revoked access tokens: {}",
                deletedRefreshTokens,
                deletedAccessTokens
        );
    }
}
