
package com.moviebooking.controller;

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

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/theatres/{theatreId}/screens")
    public ResponseEntity<ApiResponse<ScreenResponse>> addScreen(
            @PathVariable UUID theatreId,
            @Valid @RequestBody ScreenRequest request
    ) {
        ScreenEntity screen = screenService.addScreen(
                theatreId,
                request.getName(),
                request.getScreenType()
        );

        ScreenResponse screenResponse =
                screenMapper.toResponse(screen);

        ApiResponse<ScreenResponse> response =
                ApiResponse.success(
                        "Screen added successfully",
                        screenResponse
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/screens/{screenId}")
    public ResponseEntity<ApiResponse<ScreenResponse>> getScreenById(
            @PathVariable UUID screenId
    ) {
        ScreenEntity screen =
                screenService.getScreenById(screenId);

        ScreenResponse screenResponse =
                screenMapper.toResponse(screen);

        ApiResponse<ScreenResponse> response =
                ApiResponse.success(
                        "Screen retrieved by ID successfully",
                        screenResponse
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/theatres/{theatreId}/screens")
    public ResponseEntity<ApiResponse<List<ScreenResponse>>> getScreenByTheatre(
            @PathVariable UUID theatreId
    ) {
        List<ScreenEntity> screens =
                screenService.getScreensByTheatre(theatreId);

        List<ScreenResponse> screenResponses =
                screens.stream()
                        .map(screenMapper::toResponse)
                        .toList();

        ApiResponse<List<ScreenResponse>> response =
                ApiResponse.success(
                        "Screens retrieved by Theatre successfully",
                        screenResponses
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/screens")
    public ResponseEntity<ApiResponse<List<ScreenResponse>>> getAllScreens() {

        List<ScreenEntity> screens =
                screenService.getAllScreens();

        List<ScreenResponse> screenResponses =
                screens.stream()
                        .map(screenMapper::toResponse)
                        .toList();

        ApiResponse<List<ScreenResponse>> response =
                ApiResponse.success(
                        "Screens retrieved successfully",
                        screenResponses
                );

        return ResponseEntity.ok(response);
    }
}
