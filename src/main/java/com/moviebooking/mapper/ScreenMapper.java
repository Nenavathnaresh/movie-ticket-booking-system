package com.moviebooking.mapper;

import com.moviebooking.dto.ScreenResponse;
import com.moviebooking.persistence.entity.ScreenEntity;
import org.springframework.stereotype.Component;

@Component
public class ScreenMapper {

    public ScreenResponse toResponse(
            ScreenEntity screen,
            int totalSeats
    ) {
        if (screen == null) {
            throw new IllegalArgumentException(
                    "Screen cannot be null"
            );
        }

        return new ScreenResponse(
                screen.getId(),
                screen.getTheatre().getId(),
                screen.getName(),
                screen.getTheatre().getName(),
                screen.getScreenType(),
                screen.getStatus(),
                screen.getDisplayOrder(),
                totalSeats
        );
    }
}