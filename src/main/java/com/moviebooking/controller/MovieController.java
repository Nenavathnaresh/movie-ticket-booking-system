package com.moviebooking.controller;

import com.moviebooking.domain.enums.MovieSortField;
import com.moviebooking.domain.enums.SortDirection;
import com.moviebooking.domain.model.Movie;
import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.MovieRequest;
import com.moviebooking.dto.MovieResponse;
import com.moviebooking.dto.PageResponse;
import com.moviebooking.mapper.MovieMapper;
import com.moviebooking.service.MovieSearchService;
import com.moviebooking.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieSearchService movieSearchService;
    private final MovieService movieService;
    private final MovieMapper movieMapper;

    public MovieController(MovieSearchService movieSearchService, MovieMapper movieMapper, MovieService movieService) {
        if (movieSearchService == null){
            throw new IllegalArgumentException("MovieSearchService cannot be null");
        }
        if (movieMapper == null){
            throw new IllegalArgumentException("MovieMapper cannot be null");
        }
        if (movieService == null){
            throw new IllegalArgumentException("MovieService cannot be null");
        }
        this.movieSearchService = movieSearchService;
        this.movieService = movieService;
        this.movieMapper = movieMapper;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MovieResponse>> addMovie( @Valid @RequestBody MovieRequest request ) {
        Movie savedMovie = movieService.addMovie(movieMapper.toEntity(request));
        MovieResponse movieResponse = movieMapper.toResponse(savedMovie);
        ApiResponse<MovieResponse> response = ApiResponse.success("Movie added successfully", movieResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MovieResponse>>> getMovies( ) {
        List<Movie>  movies = movieService.getAllMovies();
        List<MovieResponse> movieResponse = movies.stream().map(movieMapper::toResponse).toList();
        ApiResponse<List<MovieResponse>> response = ApiResponse.success("Movies retrieved successfully", movieResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{movieId}")
    public ResponseEntity<ApiResponse<MovieResponse>> getMovieById(@PathVariable UUID movieId) {
        Movie  movie = movieService.getMovieById(movieId);
        MovieResponse movieResponse = movieMapper.toResponse(movie);
        ApiResponse<MovieResponse> response = ApiResponse.success("Movie retrieved by id successfully", movieResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/title/{title}")
    public ResponseEntity<ApiResponse<MovieResponse>> getMovieByTitle(@PathVariable String title) {
        Movie  movie = movieService.getMovieByTitle(title);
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
