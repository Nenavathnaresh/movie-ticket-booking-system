package com.moviebooking.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SeatLockCleanupScheduler {
    private final SeatLockCleanupService seatLockCleanupService;

    public SeatLockCleanupScheduler(SeatLockCleanupService seatLockCleanupService) {
        this.seatLockCleanupService = seatLockCleanupService;
    }

    @Scheduled(fixedDelay = 60000)
    public void cleanupExpiredSeatLocks() {
        int expiredSeatLockCount = seatLockCleanupService.releaseExpiredLocks();

        System.out.println("Expired seat locks released: " + expiredSeatLockCount );
    }
}
