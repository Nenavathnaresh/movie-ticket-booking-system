package com.moviebooking.service;

import com.moviebooking.domain.model.ShowSeat;
import com.moviebooking.repository.ShowSeatRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SeatLockCleanupService {
    private final ShowSeatRepository showSeatRepository;

    public SeatLockCleanupService(ShowSeatRepository showSeatRepository) {
        if (showSeatRepository == null) {
            throw new IllegalArgumentException("ShowSeatRepository cannot be null");
        }
        this.showSeatRepository = showSeatRepository;
    }
    public int releaseExpiredLocks() {
        // Implement cleanup logic
        LocalDateTime now = LocalDateTime.now();
        List<ShowSeat> expiredSeats = showSeatRepository.findExpiredLockedSeats(now);
        int releaseCount = 0;
        for (ShowSeat showSeat : expiredSeats){
            boolean released = showSeat.releaseExpiredLock(now);
            if (released){
                releaseCount++;
            }
        }
        return releaseCount;
    }
}
