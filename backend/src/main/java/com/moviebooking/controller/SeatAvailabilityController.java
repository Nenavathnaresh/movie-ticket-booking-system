package com.moviebooking.controller;

import com.moviebooking.domain.model.Show;
import com.moviebooking.domain.model.ShowSeat;
import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.SeatAvailabilityResponse;
import com.moviebooking.mapper.SeatAvailabilityMapper;
import com.moviebooking.service.ShowSearchService;
import com.moviebooking.service.ShowSeatAvailabilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class SeatAvailabilityController {
    private final ShowSeatAvailabilityService showSeatAvailabilityService;
    private final SeatAvailabilityMapper seatAvailabilityMapper;
    private final ShowSearchService showSearchService;

    public SeatAvailabilityController(ShowSeatAvailabilityService showSeatAvailabilityService, SeatAvailabilityMapper seatAvailabilityMapper, ShowSearchService showSearchService) {
        if (showSeatAvailabilityService == null){
            throw new IllegalArgumentException("ShowSeatAvailabilityService cannot be null");
        }
        if (seatAvailabilityMapper == null){
            throw new IllegalArgumentException("SeatAvailabilityMapper cannot be null");
        }
        if (showSearchService == null){
            throw new IllegalArgumentException("ShowSearchService cannot be null");
        }
        this.showSeatAvailabilityService = showSeatAvailabilityService;
        this.seatAvailabilityMapper = seatAvailabilityMapper;
        this.showSearchService = showSearchService;
    }

//    @GetMapping("/shows/{showId}/seats")
//    public ResponseEntity<ApiResponse<List<SeatAvailabilityResponse>>> getAllSeats(@PathVariable UUID showId){
//        Show show = showSearchService.getShowById(showId);
//        List<ShowSeat> showSeats = showSeatAvailabilityService.getSeatAvailability(show);
//        List<SeatAvailabilityResponse> seatAvailabilityResponses = showSeats.stream().map(seatAvailabilityMapper::toResponse).toList();
//        ApiResponse<List<SeatAvailabilityResponse>> response = ApiResponse.success("Seat availability retrieved successfully",seatAvailabilityResponses);
//        return ResponseEntity.ok(response);
//    }

}
