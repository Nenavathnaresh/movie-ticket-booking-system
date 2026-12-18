package com.moviebooking.controller;

import com.moviebooking.domain.model.Movie;
import com.moviebooking.domain.model.Screen;
import com.moviebooking.domain.model.Show;
import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.ShowRequest;
import com.moviebooking.dto.ShowResponse;
import com.moviebooking.mapper.ShowMapper;
import com.moviebooking.service.MovieService;
import com.moviebooking.service.ScreenService;
import com.moviebooking.service.ShowManagementService;
import com.moviebooking.service.ShowSearchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ShowController {
    private final ShowManagementService showManagementService;
    private final ShowSearchService showSearchService;
    private final MovieService movieService;
    private final ScreenService screenService;
    private final ShowMapper showMapper;

    public ShowController(ShowSearchService showSearchService, ShowMapper showMapper, ShowManagementService showManagementService, MovieService movieService, ScreenService screenService) {
        if (showSearchService == null){
            throw new IllegalArgumentException("ShowSearchService can not be null");
        }
        if (showMapper == null) {
            throw new IllegalArgumentException("ShowMapper cannot be null");
        }
         if (showManagementService == null) {
            throw new IllegalArgumentException("ShowManagementService cannot be null");
        }
         if (movieService == null) {
            throw new IllegalArgumentException("MovieService cannot be null");
        }
         if (screenService == null) {
            throw new IllegalArgumentException("ScreenService cannot be null");
        }

        this.showSearchService = showSearchService;
        this.showMapper = showMapper;
        this.screenService = screenService;
        this.movieService = movieService;
        this.showManagementService = showManagementService;
    }

    @PostMapping("/shows")
    public ResponseEntity<ApiResponse<ShowResponse>> scheduleShow(
            @Valid @RequestBody ShowRequest request
    ) {
        Movie movie = movieService.getMovieById(request.getMovieId());
        Screen screen = screenService.getScreenById(request.getScreenId());
        Show show = showMapper.toEntity(request, movie, screen);
        showManagementService.scheduleShow(show);
        ShowResponse showResponse = showMapper.toResponse(show);
        ApiResponse<ShowResponse> response =
                ApiResponse.success("Show scheduled successfully", showResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/shows/{showId}")
    public ResponseEntity<ApiResponse<ShowResponse>> getShowById(
            @PathVariable UUID showId
    ) {
        Show show = showSearchService.getShowById(showId);
        ShowResponse showResponse = showMapper.toResponse(show);
        ApiResponse<ShowResponse> response =
                ApiResponse.success("Show retrieved successfully", showResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/shows")
    public ResponseEntity<ApiResponse<List<ShowResponse>>> getShows(
            @RequestParam(required = false) String movieTitle,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) LocalDate date
            ){
        List<Show> shows = showSearchService.searchShows(movieTitle,city,date);
        List<ShowResponse> showResponses = shows.stream().map(showMapper::toResponse).toList();
        ApiResponse<List<ShowResponse>> response = ApiResponse.success("Shows retrieved successfully",showResponses);
        return ResponseEntity.ok(response);
    }
}
