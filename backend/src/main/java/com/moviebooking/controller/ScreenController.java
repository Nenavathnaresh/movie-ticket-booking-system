
package com.moviebooking.controller;

import com.moviebooking.domain.enums.ScreenStatus;
import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.ScreenRequest;
import com.moviebooking.dto.ScreenResponse;
import com.moviebooking.mapper.ScreenMapper;
import com.moviebooking.persistence.entity.ScreenEntity;
import com.moviebooking.service.ScreenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ScreenController {

    private final ScreenService screenService;
    private final ScreenMapper screenMapper;

    public ScreenController(
            ScreenService screenService,
            ScreenMapper screenMapper
    ) {
        if (screenService == null || screenMapper == null) {
            throw new IllegalArgumentException(
                    "Controller dependencies cannot be null"
            );
        }

        this.screenService = screenService;
        this.screenMapper = screenMapper;
    }

    // CREATE SCREEN
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/theatres/{theatreId}/screens")
    public ResponseEntity<ApiResponse<ScreenResponse>> addScreen(
            @PathVariable UUID theatreId,
            @Valid @RequestBody ScreenRequest request
    ) {
        ScreenEntity screen = screenService.addScreen(
                theatreId,
                request.getName(),
                request.getScreenType(),
                request.getDisplayOrder()
        );

        ScreenResponse screenResponse = toResponse(screen);

        ApiResponse<ScreenResponse> response =
                ApiResponse.success(
                        "Screen added successfully",
                        screenResponse
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET SCREEN BY ID
    @GetMapping("/screens/{screenId}")
    public ResponseEntity<ApiResponse<ScreenResponse>> getScreenById(
            @PathVariable UUID screenId
    ) {
        ScreenEntity screen =
                screenService.getScreenById(screenId);

        ApiResponse<ScreenResponse> response =
                ApiResponse.success(
                        "Screen retrieved by ID successfully",
                        toResponse(screen)
                );

        return ResponseEntity.ok(response);
    }

    // GET SCREENS BY THEATRE
    @GetMapping("/theatres/{theatreId}/screens")
    public ResponseEntity<ApiResponse<List<ScreenResponse>>> getScreenByTheatre(
            @PathVariable UUID theatreId
    ) {
        List<ScreenEntity> screens =
                screenService.getScreensByTheatre(theatreId);

        List<ScreenResponse> screenResponses =
                screens.stream()
                        .map(this::toResponse)
                        .toList();

        ApiResponse<List<ScreenResponse>> response =
                ApiResponse.success(
                        "Screens retrieved by Theatre successfully",
                        screenResponses
                );

        return ResponseEntity.ok(response);
    }

    // GET ALL SCREENS
    @GetMapping("/screens")
    public ResponseEntity<ApiResponse<List<ScreenResponse>>> getAllScreens() {

        List<ScreenEntity> screens =
                screenService.getAllScreens();

        List<ScreenResponse> screenResponses =
                screens.stream()
                        .map(this::toResponse)
                        .toList();

        ApiResponse<List<ScreenResponse>> response =
                ApiResponse.success(
                        "Screens retrieved successfully",
                        screenResponses
                );

        return ResponseEntity.ok(response);
    }

    // UPDATE SCREEN DETAILS
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/screens/{screenId}")
    public ResponseEntity<ApiResponse<ScreenResponse>> updateScreen(
            @PathVariable UUID screenId,
            @Valid @RequestBody ScreenRequest request
    ) {
        ScreenEntity screen = screenService.updateScreen(
                screenId,
                request.getName(),
                request.getScreenType(),
                request.getDisplayOrder()
        );

        ApiResponse<ScreenResponse> response =
                ApiResponse.success(
                        "Screen updated successfully",
                        toResponse(screen)
                );

        return ResponseEntity.ok(response);
    }

    // UPDATE SCREEN STATUS
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/screens/{screenId}/status")
    public ResponseEntity<ApiResponse<ScreenResponse>> updateScreenStatus(
            @PathVariable UUID screenId,
            @RequestParam ScreenStatus status
    ) {
        ScreenEntity screen =
                screenService.updateScreenStatus(screenId, status);

        ApiResponse<ScreenResponse> response =
                ApiResponse.success(
                        "Screen status updated successfully",
                        toResponse(screen)
                );

        return ResponseEntity.ok(response);
    }

    private ScreenResponse toResponse(ScreenEntity screen) {
        long totalSeats =
                screenService.getTotalSeats(screen.getId());

        return screenMapper.toResponse(screen, (int) totalSeats);
    }
}
