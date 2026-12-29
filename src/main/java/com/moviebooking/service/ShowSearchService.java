
package com.moviebooking.service;

import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.ShowEntity;
import com.moviebooking.persistence.repository.ShowJpaRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
                        ? null : movieTitle.trim();

        String normalizedCity =
                (city == null || city.isBlank())
                        ? null : city.trim();

        LocalDateTime startOfDay =
                date == null ? null : date.atStartOfDay();

        LocalDateTime endOfDay =
                date == null ? null : date.plusDays(1).atStartOfDay();

        Specification<ShowEntity> specification =
                (root, query, criteriaBuilder) -> {

                    List<Predicate> predicates = new ArrayList<>();

                    if (normalizedTitle != null) {
                        Join<Object, Object> movie =
                                root.join("movie");

                        predicates.add(
                                criteriaBuilder.equal(
                                        criteriaBuilder.lower(
                                                movie.get("title")
                                        ),
                                        normalizedTitle.toLowerCase()
                                )
                        );
                    }

                    if (normalizedCity != null) {
                        Join<Object, Object> screen =
                                root.join("screen");

                        Join<Object, Object> theatre =
                                screen.join("theatre");

                        predicates.add(
                                criteriaBuilder.equal(
                                        criteriaBuilder.lower(
                                                theatre.get("city")
                                        ),
                                        normalizedCity.toLowerCase()
                                )
                        );
                    }

                    if (startOfDay != null) {
                        predicates.add(
                                criteriaBuilder.greaterThanOrEqualTo(
                                        root.get("startTime"),
                                        startOfDay
                                )
                        );
                    }

                    if (endOfDay != null) {
                        predicates.add(
                                criteriaBuilder.lessThan(
                                        root.get("startTime"),
                                        endOfDay
                                )
                        );
                    }

                    return criteriaBuilder.and(
                            predicates.toArray(new Predicate[0])
                    );
                };

        return showJpaRepository.findAll(specification);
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
