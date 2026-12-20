package com.moviebooking.service;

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

        if (!newShow.getStartTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Show start time must be in the future"
            );
        }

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