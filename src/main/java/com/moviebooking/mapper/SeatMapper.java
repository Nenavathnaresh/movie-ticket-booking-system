package com.moviebooking.mapper;

import com.moviebooking.domain.model.Screen;
import com.moviebooking.domain.model.Seat;
import com.moviebooking.dto.SeatRequest;
import com.moviebooking.dto.SeatResponse;
import com.moviebooking.persistence.entity.SeatEntity;
import org.springframework.stereotype.Component;

@Component
public class SeatMapper {

    public Seat toEntity(SeatRequest request, Screen screen){
        if (request == null){
            throw new IllegalArgumentException("SeatRequest cannot be null");
        }
        if (screen == null){
            throw new IllegalArgumentException("Screen cannot be null");
        }
        return new Seat(
                request.getSeatNumber(),
                request.getRow(),
                request.getSeatType(),
                screen
        );
    }

    public SeatResponse toResponse(SeatEntity seat){
        if (seat == null){
            throw new IllegalArgumentException("Seat cannot be null");
        }
        return new SeatResponse(
                seat.getId(),
                seat.getScreen().getId(),
                seat.getScreen().getName(),
                seat.getSeatNumber(),
                seat.getRow(),
                seat.getSeatType()
        );
    }
}
