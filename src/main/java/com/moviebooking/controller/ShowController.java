package com.moviebooking.controller;

import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.ShowRequest;
import com.moviebooking.dto.ShowResponse;
import com.moviebooking.mapper.ShowMapper;
import com.moviebooking.persistence.entity.MovieEntity;
import com.moviebooking.persistence.entity.ScreenEntity;
import com.moviebooking.persistence.entity.ShowEntity;
import com.moviebooking.service.MovieService;
import com.moviebooking.service.ScreenService;
import com.moviebooking.service.ShowManagementService;
import com.moviebooking.service.ShowSearchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/shows")
    public ResponseEntity<ApiResponse<ShowResponse>> scheduleShow(
            @Valid @RequestBody ShowRequest request
    ) {
        MovieEntity movie = movieService.getMovieById(request.getMovieId());
        ScreenEntity screen = screenService.getScreenById(request.getScreenId());

        ShowEntity show = showMapper.toEntity(request, movie, screen);

        ShowEntity savedShow = showManagementService.scheduleShow(show);

        // Fetch the saved show with movie, screen and theatre details.
        ShowEntity showWithDetails =
                showSearchService.getShowById(savedShow.getId());

        ShowResponse showResponse = showMapper.toResponse(showWithDetails);

        ApiResponse<ShowResponse> response =
                ApiResponse.success("Show scheduled successfully", showResponse);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/shows/{showId}")
    public ResponseEntity<ApiResponse<ShowResponse>> getShowById(
            @PathVariable UUID showId
    ) {
        ShowEntity show = showSearchService.getShowById(showId);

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
    ) {
        List<ShowEntity> shows =
                showSearchService.searchShows(movieTitle, city, date);

        List<ShowResponse> showResponses =
                shows.stream()
                        .map(showMapper::toResponse)
                        .toList();

        ApiResponse<List<ShowResponse>> response =
                ApiResponse.success(
                        "Shows retrieved successfully",
                        showResponses
                );

        return ResponseEntity.ok(response);
    }

}
