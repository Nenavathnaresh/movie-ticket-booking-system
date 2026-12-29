package com.moviebooking.mapper;

import com.moviebooking.domain.model.ShowSeat;
import com.moviebooking.dto.ShowSeatResponse;
import com.moviebooking.persistence.entity.ShowSeatEntity;
import org.springframework.stereotype.Component;

@Component
public class ShowSeatMapper {

    public ShowSeatResponse toResponse(ShowSeatEntity showSeat){
        if (showSeat == null){
            throw new IllegalArgumentException("ShowSeat cannot be null");
        }

        return new ShowSeatResponse(
                showSeat.getId(),
                showSeat.getShow().getId(),
                showSeat.getSeat().getId(),
                showSeat.getSeat().getSeatNumber(),
                showSeat.getSeat().getRow(),
                showSeat.getSeat().getSeatType(),
                showSeat.getPrice(),
                showSeat.getStatus()

        );
    }
}
