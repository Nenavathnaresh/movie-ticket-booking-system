package com.moviebooking.mapper;

import com.moviebooking.domain.model.ShowSeat;
import com.moviebooking.dto.SeatAvailabilityResponse;
import org.springframework.stereotype.Component;

@Component
public class SeatAvailabilityMapper {

    public SeatAvailabilityResponse toResponse(ShowSeat showSeat){
        if (showSeat == null){
            throw new IllegalArgumentException("ShowSeat can't be null");
        }

        return new SeatAvailabilityResponse(
                showSeat.getId(),
                showSeat.getSeat().getSeatNumber(),
                showSeat.getSeat().getRow(),
                showSeat.getSeat().getSeatType(),
                showSeat.getPrice(),
                showSeat.getStatus()
        );
    }
}
