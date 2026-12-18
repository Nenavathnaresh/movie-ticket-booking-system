package com.moviebooking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


@Component
public class SeatLockCleanupScheduler {
    private final SeatLockCleanupService seatLockCleanupService;
    private static final Logger logger = LoggerFactory.getLogger(SeatLockCleanupScheduler.class);

    public SeatLockCleanupScheduler(SeatLockCleanupService seatLockCleanupService) {
        this.seatLockCleanupService = seatLockCleanupService;
    }

    @Scheduled(fixedDelay = 60000)
    public void cleanupExpiredSeatLocks() {
        int expiredSeatLockCount = seatLockCleanupService.releaseExpiredLocks();
        logger.info("Expired seat locks released: {} ", expiredSeatLockCount);
    }
}
