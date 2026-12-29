
package com.moviebooking.controller;

import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.TheatreRequest;
import com.moviebooking.dto.TheatreResponse;
import com.moviebooking.mapper.TheatreMapper;
import com.moviebooking.persistence.entity.TheatreEntity;
import com.moviebooking.service.TheatreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/theatres")
public class TheatreController {

    private final TheatreService theatreService;
    private final TheatreMapper theatreMapper;

    public TheatreController(
            TheatreService theatreService,
            TheatreMapper theatreMapper
    ) {
        if (theatreService == null || theatreMapper == null) {
            throw new IllegalArgumentException(
                    "Controller dependencies cannot be null"
            );
        }

        this.theatreService = theatreService;
        this.theatreMapper = theatreMapper;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<TheatreResponse>> addTheatre(
            @Valid @RequestBody TheatreRequest request
    ) {
        TheatreEntity theatre = theatreService.addTheatre(
                request.getName(),
                request.getCity(),
                request.getAddress(),
                request.getImageUrl()
        );

        TheatreResponse theatreResponse =
                theatreMapper.toResponse(theatre, theatreService.getScreenCount(theatre.getId()));

        ApiResponse<TheatreResponse> response =
                ApiResponse.success(
                        "Theatre added successfully",
                        theatreResponse
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{theatreId}")
    public ResponseEntity<ApiResponse<TheatreResponse>> getTheatreById(
            @PathVariable UUID theatreId
    ) {
        TheatreEntity theatre =
                theatreService.getTheatreById(theatreId);

        TheatreResponse theatreResponse =
                theatreMapper.toResponse(theatre, theatreService.getScreenCount(theatre.getId()));

        ApiResponse<TheatreResponse> response =
                ApiResponse.success(
                        "Theatre retrieved by ID successfully",
                        theatreResponse
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<ApiResponse<TheatreResponse>> getTheatreByName(
            @PathVariable String name
    ) {
        TheatreEntity theatre =
                theatreService.getTheatreByName(name);

        TheatreResponse theatreResponse =
                theatreMapper.toResponse(theatre, theatreService.getScreenCount(theatre.getId()));

        ApiResponse<TheatreResponse> response =
                ApiResponse.success(
                        "Theatre retrieved by name successfully",
                        theatreResponse
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/city/{city}")
    public ResponseEntity<ApiResponse<List<TheatreResponse>>> getTheatreByCity(
            @PathVariable String city
    ) {
        List<TheatreEntity> theatres =
                theatreService.getTheatresByCity(city);

        List<TheatreResponse> theatreResponses = theatres.stream()
                .map(theatre -> theatreMapper.toResponse(
                        theatre,
                        theatreService.getScreenCount(theatre.getId())
                ))
                .toList();

        ApiResponse<List<TheatreResponse>> response =
                ApiResponse.success(
                        "Theatres retrieved by city successfully",
                        theatreResponses
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TheatreResponse>>> getAllTheatres() {

        List<TheatreEntity> theatres =
                theatreService.getAllTheatres();

        List<TheatreResponse> theatreResponses = theatres.stream()
                .map(theatre -> theatreMapper.toResponse(
                        theatre,
                        theatreService.getScreenCount(theatre.getId())
                ))
                .toList();

        ApiResponse<List<TheatreResponse>> response =
                ApiResponse.success(
                        "Theatres retrieved successfully",
                        theatreResponses
                );

        return ResponseEntity.ok(response);
    }
}
