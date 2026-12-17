package com.moviebooking.controller;

import com.moviebooking.domain.enums.MovieSortField;
import com.moviebooking.domain.enums.SortDirection;
import com.moviebooking.domain.model.Movie;
import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.MovieResponse;
import com.moviebooking.dto.PageResponse;
import com.moviebooking.mapper.MovieMapper;
import com.moviebooking.service.MovieSearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MovieController {

    private final MovieSearchService movieSearchService;
    private final MovieMapper movieMapper;

    public MovieController(MovieSearchService movieSearchService, MovieMapper movieMapper) {
        if (movieSearchService == null){
            throw new IllegalArgumentException("MovieSearchService cannot be null");
        }
        if (movieMapper == null){
            throw new IllegalArgumentException("MovieMapper cannot be null");
        }
        this.movieSearchService = movieSearchService;
        this.movieMapper = movieMapper;
    }

    @GetMapping("/movies/search")
    public ResponseEntity<ApiResponse<PageResponse<MovieResponse>>> searchMovies(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Integer minDuration,
            @RequestParam(required = false) Integer maxDuration,
            @RequestParam(defaultValue = "TITLE") MovieSortField sortBy,
            @RequestParam(defaultValue = "ASC") SortDirection direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<Movie> moviePage =
                movieSearchService.searchMoviesWithPagination(
                        title,
                        language,
                        genre,
                        minDuration,
                        maxDuration,
                        sortBy,
                        direction,
                        page,
                        size
                );

        List<MovieResponse> movieResponses =
                moviePage.getContent()
                        .stream()
                        .map(movieMapper::toResponse)
                        .toList();

        PageResponse<MovieResponse> responsePage =
                new PageResponse<>(
                        movieResponses,
                        moviePage.getCurrentPage(),
                        moviePage.getPageSize(),
                        moviePage.getTotalElements()
                );

        ApiResponse<PageResponse<MovieResponse>> response =
                ApiResponse.success(
                        "Movies retrieved successfully",
                        responsePage
                );

        return ResponseEntity.ok(response);
    }
}
