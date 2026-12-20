
package com.moviebooking.service;

import com.moviebooking.domain.enums.ShowSeatStatus;
import com.moviebooking.persistence.entity.ShowSeatEntity;
import com.moviebooking.persistence.repository.ShowSeatJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class SeatLockCleanupService {

    private final ShowSeatJpaRepository showSeatJpaRepository;

    public SeatLockCleanupService(
            ShowSeatJpaRepository showSeatJpaRepository
    ) {
        this.showSeatJpaRepository =
                Objects.requireNonNull(showSeatJpaRepository);
    }

    @Transactional
    public int releaseExpiredLocks() {

        // Capture cutoff for selecting expired seats.
        LocalDateTime expiryCutoff = LocalDateTime.now();

        List<ShowSeatEntity> expiredSeats =
                showSeatJpaRepository.findExpiredSeatsForUpdate(
                        ShowSeatStatus.LOCKED,
                        expiryCutoff
                );

        // Capture fresh time after acquiring all row locks.
        LocalDateTime now = LocalDateTime.now();

        int releaseCount = 0;

        for (ShowSeatEntity showSeat : expiredSeats) {
            if (showSeat.releaseExpiredLock(now)) {
                releaseCount++;
            }
        }

        return releaseCount;
    }
}
