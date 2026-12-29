
package com.moviebooking.service;

import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.MovieEntity;
import com.moviebooking.persistence.repository.MovieJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class MovieService {

    private final MovieJpaRepository movieJpaRepository;

    public MovieService(MovieJpaRepository movieJpaRepository) {
        this.movieJpaRepository = Objects.requireNonNull(movieJpaRepository);
    }

    @Transactional
    public MovieEntity addMovie(MovieEntity movie) {
        if (movie == null) {
            throw new IllegalArgumentException("Movie cannot be null");
        }

        return movieJpaRepository.save(movie);
    }

    @Transactional(readOnly = true)
    public MovieEntity getMovieById(UUID movieId) {
        if (movieId == null) {
            throw new IllegalArgumentException("Movie ID cannot be null");
        }

        return movieJpaRepository.findByIdWithDetails(movieId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Movie not found: " + movieId)
                );
    }

    @Transactional(readOnly = true)
    public MovieEntity getMovieByTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Movie title cannot be empty");
        }

        return movieJpaRepository.findByTitleIgnoreCase(title.trim())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Movie not found: " + title)
                );
    }

    @Transactional(readOnly = true)
    public List<MovieEntity> getAllMovies() {
        return movieJpaRepository.findAllWithDetails();
    }
}
