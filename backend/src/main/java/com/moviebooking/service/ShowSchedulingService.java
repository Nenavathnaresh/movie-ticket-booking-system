
package com.moviebooking.service;

import com.moviebooking.domain.enums.ScreenStatus;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.ShowEntity;
import com.moviebooking.persistence.repository.ShowJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ShowSchedulingService {

    private final ShowJpaRepository showJpaRepository;

    public ShowSchedulingService(ShowJpaRepository showJpaRepository) {
        if (showJpaRepository == null) {
            throw new IllegalArgumentException(
                    "ShowJpaRepository cannot be null"
            );
        }

        this.showJpaRepository = showJpaRepository;
    }

    @Transactional
    public ShowEntity scheduleShow(ShowEntity newShow) {

        if (newShow == null) {
            throw new IllegalArgumentException("Show cannot be null");
        }

        // Validate screen status
        if (newShow.getScreen().getStatus() != ScreenStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Cannot schedule a show on an inactive or maintenance screen"
            );
        }

        // Validate show start time
        if (!newShow.getStartTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Show start time must be in the future"
            );
        }

        // Check screen scheduling conflicts
        boolean overlappingShow =
                showJpaRepository.existsOverlappingShow(
                        newShow.getScreen().getId(),
                        newShow.getStartTime(),
                        newShow.getEndTime()
                );

        if (overlappingShow) {
            throw new IllegalStateException(
                    "Screen is already occupied during this time"
            );
        }

        return showJpaRepository.save(newShow);
    }
}
