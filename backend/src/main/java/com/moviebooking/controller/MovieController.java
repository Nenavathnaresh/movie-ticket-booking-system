package com.moviebooking.controller;

import com.moviebooking.domain.enums.MovieSortField;
import com.moviebooking.domain.enums.MovieStatus;
import com.moviebooking.domain.enums.SortDirection;
import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.MovieRequest;
import com.moviebooking.dto.MovieResponse;
import com.moviebooking.dto.PageResponse;
import com.moviebooking.mapper.MovieMapper;
import com.moviebooking.persistence.entity.MovieEntity;
import com.moviebooking.service.MovieSearchService;
import com.moviebooking.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieSearchService movieSearchService;
    private final MovieService movieService;
    private final MovieMapper movieMapper;

    public MovieController( MovieSearchService movieSearchService, MovieMapper movieMapper,
            MovieService movieService) {
        this.movieSearchService = movieSearchService;
        this.movieService = movieService;
        this.movieMapper = movieMapper;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<MovieResponse>> addMovie(
            @Valid @RequestBody MovieRequest request
    ) {
        MovieEntity movie = movieMapper.toEntity(request);

        MovieEntity savedMovie = movieService.addMovie(movie);

        MovieResponse movieResponse = movieMapper.toResponse(savedMovie);

        ApiResponse<MovieResponse> response =
                ApiResponse.success(
                        "Movie added successfully",
                        movieResponse
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MovieResponse>>> getMovies( ) {
        List<MovieEntity>  movies = movieService.getAllMovies();
        List<MovieResponse> movieResponse = movies.stream().map(movieMapper::toResponse).toList();
        ApiResponse<List<MovieResponse>> response = ApiResponse.success("Movies retrieved successfully", movieResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{movieId}")
    public ResponseEntity<ApiResponse<MovieResponse>> getMovieById(@PathVariable UUID movieId) {
        MovieEntity  movie = movieService.getMovieById(movieId);
        MovieResponse movieResponse = movieMapper.toResponse(movie);
        ApiResponse<MovieResponse> response = ApiResponse.success("Movie retrieved by id successfully", movieResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/title/{title}")
    public ResponseEntity<ApiResponse<MovieResponse>> getMovieByTitle(@PathVariable String title) {
        MovieEntity  movie = movieService.getMovieByTitle(title);
        MovieResponse movieResponse = movieMapper.toResponse(movie);
        ApiResponse<MovieResponse> response = ApiResponse.success("Movie retrieved by title successfully", movieResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<MovieResponse>>> searchMovies(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Integer minDuration,
            @RequestParam(required = false) Integer maxDuration,
            @RequestParam(defaultValue = "TITLE") MovieSortField sortBy,
            @RequestParam(defaultValue = "ASC") SortDirection direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) MovieStatus status,
            @RequestParam(required = false) Boolean featured
    ) {

        PageResponse<MovieEntity> moviePage =
                movieSearchService.searchMoviesWithPagination(
                        title,
                        language,
                        genre,
                        status,
                        featured,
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
