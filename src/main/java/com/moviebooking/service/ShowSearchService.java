package com.moviebooking.service;

import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.ShowEntity;
import com.moviebooking.persistence.repository.ShowJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ShowSearchService {

    private final ShowJpaRepository showJpaRepository;

    public ShowSearchService(ShowJpaRepository showJpaRepository) {
        if (showJpaRepository == null) {
            throw new IllegalArgumentException(
                    "ShowJpaRepository cannot be null"
            );
        }

        this.showJpaRepository = showJpaRepository;
    }

    @Transactional(readOnly = true)
    public List<ShowEntity> searchShows(
            String movieTitle,
            String city,
            LocalDate date
    ) {

        String normalizedTitle =
                (movieTitle == null || movieTitle.isBlank())
                        ? null
                        : movieTitle.trim();

        String normalizedCity =
                (city == null || city.isBlank())
                        ? null
                        : city.trim();

        LocalDateTime startOfDay =
                date == null ? null : date.atStartOfDay();

        LocalDateTime endOfDay =
                date == null ? null : date.plusDays(1).atStartOfDay();

        return showJpaRepository.searchShows(
                normalizedTitle,
                normalizedCity,
                startOfDay,
                endOfDay
        );
    }

    @Transactional(readOnly = true)
    public ShowEntity getShowById(UUID showId) {

        if (showId == null) {
            throw new IllegalArgumentException(
                    "ShowId cannot be null"
            );
        }

        return showJpaRepository.findWithDetailsById(showId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Show not found with ID: " + showId
                        )
                );
    }
}