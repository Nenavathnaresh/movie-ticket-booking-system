package com.moviebooking.repository;

import com.moviebooking.domain.enums.BookingSortField;
import com.moviebooking.domain.enums.MovieSortField;
import com.moviebooking.domain.enums.SortDirection;
import com.moviebooking.domain.model.Booking;
import com.moviebooking.domain.model.Movie;
import com.moviebooking.dto.PageResponse;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class MovieRepository {

    private final List<Movie> movies = new ArrayList<>();

    public void save(Movie movie) {
        if (movie == null){
            throw new IllegalArgumentException("Movie cannot be null");
        }
        boolean alreadyExists = movies.stream()
                .anyMatch(existingMovie -> existingMovie.getId().equals(movie.getId()));
        if (alreadyExists){
            throw new IllegalArgumentException("Movie already exists");
        }
        movies.add(movie);
    }

    public Optional<Movie> findById(UUID id) {
        if (id == null){
            throw new IllegalArgumentException("Movie ID cannot be null");
        }
        return movies.stream().filter(movie -> movie.getId().equals(id)).findFirst();
    }

    public Optional<Movie> findByTitle(String title) {
        if (title == null || title.isBlank()){
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        return movies.stream().filter(movie -> movie.getTitle().equalsIgnoreCase(title)).findFirst();
    }

    public List<Movie> findAll() {
        return List.copyOf(movies);
    }

    public List<Movie> searchMovies(
            String title,
            String language,
            String genre,
            Integer minDuration,
            Integer maxDuration,
            MovieSortField sortBy,
            SortDirection direction
    ) {
        // Validate duration range
        if (minDuration != null && minDuration < 0) {
            throw new IllegalArgumentException(
                    "Minimum duration cannot be negative"
            );
        }

        if (maxDuration != null && maxDuration < 0) {
            throw new IllegalArgumentException(
                    "Maximum duration cannot be negative"
            );
        }

        if (minDuration != null && maxDuration != null
                && minDuration > maxDuration) {
            throw new IllegalArgumentException(
                    "Minimum duration cannot be greater than maximum duration"
            );
        }

        // Normalize optional string filters
        String searchTitle = title == null || title.isBlank()
                ? null : title.trim();

        String searchLanguage = language == null || language.isBlank()
                ? null : language.trim();

        String searchGenre = genre == null || genre.isBlank()
                ? null : genre.trim();

        // Default sorting
        if (sortBy == null) {
            sortBy = MovieSortField.TITLE;
        }

        if (direction == null) {
            direction = SortDirection.ASC;
        }

        // Create sorting comparator
        Comparator<Movie> comparator = switch (sortBy) {
            case TITLE -> Comparator.comparing(
                    Movie::getTitle,
                    String.CASE_INSENSITIVE_ORDER
            );

            case DURATION -> Comparator.comparingInt(
                    Movie::getDurationInMinutes
            );
        };

        if (direction == SortDirection.DESC) {
            comparator = comparator.reversed();
        }

        // Filter -> Sort -> Return
        return movies.stream()
                .filter(movie -> searchTitle == null
                        || movie.getTitle().toLowerCase(Locale.ROOT)
                        .contains(searchTitle.toLowerCase(Locale.ROOT)))
                .filter(movie -> searchLanguage == null
                        || movie.getLanguage().equalsIgnoreCase(searchLanguage))
                .filter(movie -> searchGenre == null
                        || movie.getGenre().equalsIgnoreCase(searchGenre))
                .filter(movie -> minDuration == null
                        || movie.getDurationInMinutes() >= minDuration)
                .filter(movie -> maxDuration == null
                        || movie.getDurationInMinutes() <= maxDuration)
                .sorted(comparator.thenComparing(Movie::getId))
                .toList();
    }

    public PageResponse<Movie> searchMoviesWithPagination(
            String title,
            String language,
            String genre,
            Integer minDuration,
            Integer maxDuration,
            MovieSortField sortBy,
            SortDirection direction,
            int currentPage,
            int pageSize
    ) {
        // Validate pagination
        if (currentPage < 0) {
            throw new IllegalArgumentException( "Current page cannot be negative" );
        }

        if (pageSize <= 0) {
            throw new IllegalArgumentException( "Page size must be greater than zero" );
        }

        // Get filtered and sorted movies
        List<Movie> filteredMovies = searchMovies(
                title,
                language,
                genre,
                minDuration,
                maxDuration,
                sortBy,
                direction
        );

        // Calculate total matching movies
        long totalElements = filteredMovies.size();

        // Calculate pagination indexes
        long startIndex = (long) currentPage * pageSize;
        long endIndex = Math.min(startIndex + pageSize, totalElements);

        // Handle page beyond available results
        List<Movie> pageContent;

        if (startIndex >= totalElements) {
            pageContent = List.of();
        } else {
            pageContent = filteredMovies.subList( (int) startIndex, (int) endIndex );
        }

        // Return paginated response
        return new PageResponse<>(
                pageContent,
                currentPage,
                pageSize,
                totalElements
        );
    }

}
