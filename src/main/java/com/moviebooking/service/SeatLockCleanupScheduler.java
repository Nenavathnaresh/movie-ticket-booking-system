
package com.moviebooking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class SeatLockCleanupScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(SeatLockCleanupScheduler.class);

    private final SeatLockCleanupService seatLockCleanupService;

    public SeatLockCleanupScheduler(
            SeatLockCleanupService seatLockCleanupService
    ) {
        this.seatLockCleanupService =
                Objects.requireNonNull(seatLockCleanupService);
    }

    @Scheduled(fixedDelayString = "${booking.seat-lock.cleanup-delay:60000}")
    public void cleanupExpiredSeatLocks() {

        try {
            int expiredSeatLockCount =
                    seatLockCleanupService.releaseExpiredLocks();

            if (expiredSeatLockCount > 0) {
                logger.info(
                        "Expired seat locks released: {}",
                        expiredSeatLockCount
                );
            }

        } catch (Exception exception) {
            logger.error(
                    "Failed to clean up expired seat locks",
                    exception
            );
        }
    }
}
