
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
            throw new IllegalArgumentException("MovieId cannot be null");
        }

        return movieJpaRepository.findById(movieId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Movie is not found with ID " + movieId
                        )
                );
    }

    @Transactional(readOnly = true)
    public MovieEntity getMovieByTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "Title cannot be null or blank"
            );
        }

        return movieJpaRepository.findByTitleIgnoreCase(title.trim())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Movie is not found with title " + title
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<MovieEntity> getAllMovies() {
        return movieJpaRepository.findAll();
    }
}
