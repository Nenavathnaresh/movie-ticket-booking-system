
package com.moviebooking.controller;

import com.moviebooking.persistence.entity.SeatEntity;
import com.moviebooking.dto.*;
import com.moviebooking.mapper.SeatMapper;
import com.moviebooking.service.SeatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class SeatController {

    private final SeatService seatService;
    private final SeatMapper seatMapper;

    public SeatController(SeatService seatService, SeatMapper seatMapper) {
        if (seatService == null) {
            throw new IllegalArgumentException("SeatService cannot be null");
        }
        if (seatMapper == null) {
            throw new IllegalArgumentException("SeatMapper cannot be null");
        }

        this.seatService = seatService;
        this.seatMapper = seatMapper;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/screens/{screenId}/seats")
    public ResponseEntity<ApiResponse<SeatResponse>> addSeat(
            @PathVariable UUID screenId,
            @Valid @RequestBody SeatRequest request
    ) {
        SeatEntity seat = seatService.addSeat(
                screenId,
                request.getSeatNumber(),
                request.getRow(),
                request.getSeatType()
        );

        SeatResponse seatResponse = seatMapper.toResponse(seat);

        ApiResponse<SeatResponse> response =
                ApiResponse.success("Seat added successfully", seatResponse);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/seats/{seatId}")
    public ResponseEntity<ApiResponse<SeatResponse>> getSeatById(
            @PathVariable UUID seatId
    ) {
        SeatEntity seat = seatService.getSeatById(seatId);

        SeatResponse seatResponse = seatMapper.toResponse(seat);

        ApiResponse<SeatResponse> response =
                ApiResponse.success("Seat retrieved by ID successfully", seatResponse);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/screens/{screenId}/seats")
    public ResponseEntity<ApiResponse<List<SeatResponse>>> getSeatsByScreen(
            @PathVariable UUID screenId
    ) {
        List<SeatEntity> seats = seatService.getSeatsByScreen(screenId);

        List<SeatResponse> seatResponses = seats.stream()
                .map(seatMapper::toResponse)
                .toList();

        ApiResponse<List<SeatResponse>> response =
                ApiResponse.success("Seats retrieved by Screen successfully", seatResponses);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/seats")
    public ResponseEntity<ApiResponse<List<SeatResponse>>> getAllSeats() {
        List<SeatEntity> seats = seatService.getAllSeats();

        List<SeatResponse> seatResponses = seats.stream()
                .map(seatMapper::toResponse)
                .toList();

        ApiResponse<List<SeatResponse>> response =
                ApiResponse.success("Seats retrieved successfully", seatResponses);

        return ResponseEntity.ok(response);
    }
}
