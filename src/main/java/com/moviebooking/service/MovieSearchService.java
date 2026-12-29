
package com.moviebooking.service;

import com.moviebooking.domain.enums.MovieSortField;
import com.moviebooking.domain.enums.MovieStatus;
import com.moviebooking.domain.enums.SortDirection;
import com.moviebooking.dto.PageResponse;
import com.moviebooking.persistence.entity.MovieEntity;
import com.moviebooking.persistence.repository.MovieJpaRepository;
import com.moviebooking.persistence.specification.MovieSpecification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class MovieSearchService {

    private static final int MAX_PAGE_SIZE = 100;

    private final MovieJpaRepository movieJpaRepository;

    public MovieSearchService(MovieJpaRepository movieJpaRepository) {
        this.movieJpaRepository = Objects.requireNonNull(movieJpaRepository);
    }

    @Transactional(readOnly = true)
    public List<MovieEntity> searchMovies(
            String title,
            String language,
            String genre,
            MovieStatus status,
            Boolean featured,
            Integer minDuration,
            Integer maxDuration,
            MovieSortField sortBy,
            SortDirection direction
    ) {
        validateDurationRange(minDuration, maxDuration);

        Sort sort = buildSort(sortBy, direction);

        List<MovieEntity> movies = movieJpaRepository.findAll(
                MovieSpecification.searchMovies(
                        title,
                        language,
                        genre,
                        status,
                        featured,
                        minDuration,
                        maxDuration
                ),
                sort
        );

        return fetchMoviesWithDetails(movies);
    }

    @Transactional(readOnly = true)
    public PageResponse<MovieEntity> searchMoviesWithPagination(
            String title,
            String language,
            String genre,
            MovieStatus status,
            Boolean featured,
            Integer minDuration,
            Integer maxDuration,
            MovieSortField sortBy,
            SortDirection direction,
            int currentPage,
            int pageSize
    ) {
        validatePagination(currentPage, pageSize);
        validateDurationRange(minDuration, maxDuration);

        Sort sort = buildSort(sortBy, direction);

        Pageable pageable = PageRequest.of(
                currentPage,
                pageSize,
                sort
        );

        // Query 1: Fetch the requested page.
        Page<MovieEntity> moviePage = movieJpaRepository.findAll(
                MovieSpecification.searchMovies(
                        title,
                        language,
                        genre,
                        status,
                        featured,
                        minDuration,
                        maxDuration
                ),
                pageable
        );

        // Query 2: Fetch genres and cast for movies on that page.
        List<MovieEntity> moviesWithDetails =
                fetchMoviesWithDetails(moviePage.getContent());

        // Preserve pagination metadata.
        return new PageResponse<>(
                moviesWithDetails,
                moviePage.getNumber(),
                moviePage.getSize(),
                moviePage.getTotalElements()
        );
    }

    private List<MovieEntity> fetchMoviesWithDetails(
            List<MovieEntity> movies
    ) {
        if (movies == null || movies.isEmpty()) {
            return List.of();
        }

        List<UUID> movieIds = movies.stream()
                .map(MovieEntity::getId)
                .toList();

        List<MovieEntity> detailedMovies =
                movieJpaRepository.findAllByIdWithDetails(movieIds);

        // Restore original ordering.
        Map<UUID, MovieEntity> moviesById = new HashMap<>();

        for (MovieEntity movie : detailedMovies) {
            moviesById.put(movie.getId(), movie);
        }

        return movies.stream()
                .map(movie -> {
                    MovieEntity detailedMovie =
                            moviesById.get(movie.getId());

                    if (detailedMovie == null) {
                        throw new IllegalStateException(
                                "Movie details not found for ID: "
                                        + movie.getId()
                        );
                    }

                    return detailedMovie;
                })
                .toList();
    }

    private Sort buildSort(
            MovieSortField sortBy,
            SortDirection direction
    ) {
        if (sortBy == null) {
            sortBy = MovieSortField.TITLE;
        }

        if (direction == null) {
            direction = SortDirection.ASC;
        }

        String property = switch (sortBy) {
            case TITLE -> "title";
            case DURATION -> "durationInMinutes";
        };

        Sort.Direction sortDirection =
                direction == SortDirection.ASC
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        return Sort.by(sortDirection, property)
                .and(Sort.by(sortDirection, "id"));
    }

    private void validatePagination(
            int currentPage,
            int pageSize
    ) {
        if (currentPage < 0) {
            throw new IllegalArgumentException(
                    "Page cannot be negative"
            );
        }

        if (pageSize <= 0 || pageSize > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and " + MAX_PAGE_SIZE
            );
        }
    }

    private void validateDurationRange(
            Integer minDuration,
            Integer maxDuration
    ) {
        if (minDuration != null && minDuration <= 0) {
            throw new IllegalArgumentException(
                    "Minimum duration must be greater than zero"
            );
        }

        if (maxDuration != null && maxDuration <= 0) {
            throw new IllegalArgumentException(
                    "Maximum duration must be greater than zero"
            );
        }

        if (minDuration != null
                && maxDuration != null
                && minDuration > maxDuration) {
            throw new IllegalArgumentException(
                    "Minimum duration cannot be greater than maximum duration"
            );
        }
    }
}
