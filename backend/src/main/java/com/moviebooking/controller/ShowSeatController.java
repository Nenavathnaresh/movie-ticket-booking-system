
package com.moviebooking.controller;

import com.moviebooking.persistence.entity.ShowEntity;
import com.moviebooking.persistence.entity.ShowSeatEntity;
import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.ShowSeatResponse;
import com.moviebooking.mapper.ShowSeatMapper;
import com.moviebooking.service.ShowSearchService;
import com.moviebooking.service.ShowSeatAvailabilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/shows")
public class ShowSeatController {

    private final ShowSearchService showSearchService;
    private final ShowSeatAvailabilityService showSeatAvailabilityService;
    private final ShowSeatMapper showSeatMapper;

    public ShowSeatController(
            ShowSearchService showSearchService,
            ShowSeatAvailabilityService showSeatAvailabilityService,
            ShowSeatMapper showSeatMapper
    ) {
        if (showSearchService == null) {
            throw new IllegalArgumentException("ShowSearchService cannot be null");
        }
        if (showSeatAvailabilityService == null) {
            throw new IllegalArgumentException("ShowSeatAvailabilityService cannot be null");
        }
        if (showSeatMapper == null) {
            throw new IllegalArgumentException("ShowSeatMapper cannot be null");
        }

        this.showSearchService = showSearchService;
        this.showSeatAvailabilityService = showSeatAvailabilityService;
        this.showSeatMapper = showSeatMapper;
    }

    @GetMapping("/{showId}/seats")
    public ResponseEntity<ApiResponse<List<ShowSeatResponse>>> getShowSeats(
            @PathVariable UUID showId
    ) {
        ShowEntity show = showSearchService.getShowById(showId);

        List<ShowSeatEntity> showSeats =
                showSeatAvailabilityService.getSeatAvailability(show);

        List<ShowSeatResponse> showSeatResponses = showSeats.stream()
                .map(showSeatMapper::toResponse)
                .toList();

        ApiResponse<List<ShowSeatResponse>> response =
                ApiResponse.success(
                        "Show seats are retrieved successfully",
                        showSeatResponses
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{showId}/seats/available")
    public ResponseEntity<ApiResponse<List<ShowSeatResponse>>> getAvailableShowSeats(
            @PathVariable UUID showId
    ) {
        ShowEntity show = showSearchService.getShowById(showId);

        List<ShowSeatEntity> availableSeats =
                showSeatAvailabilityService.getAvailableSeats(show);

        List<ShowSeatResponse> responses = availableSeats.stream()
                .map(showSeatMapper::toResponse)
                .toList();

        ApiResponse<List<ShowSeatResponse>> response =
                ApiResponse.success(
                        "Available show seats retrieved successfully",
                        responses
                );

        return ResponseEntity.ok(response);
    }
}
