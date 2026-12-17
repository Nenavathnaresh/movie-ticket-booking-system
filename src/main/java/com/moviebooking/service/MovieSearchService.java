package com.moviebooking.service;

import com.moviebooking.domain.enums.MovieSortField;
import com.moviebooking.domain.enums.SortDirection;
import com.moviebooking.domain.model.Movie;
import com.moviebooking.dto.PageResponse;
import com.moviebooking.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieSearchService {
    private final MovieRepository movieRepository;

    public MovieSearchService(MovieRepository movieRepository) {
        if (movieRepository == null) {
            throw new IllegalArgumentException("MovieRepository cannot be null");
        }
        this.movieRepository = movieRepository;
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
        return movieRepository.searchMovies(title,language,genre,minDuration,maxDuration,sortBy,direction);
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
    ){
        return movieRepository.searchMoviesWithPagination(title,language,genre,minDuration,maxDuration,sortBy,direction,currentPage,pageSize);
    }
}
