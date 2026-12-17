package com.moviebooking.mapper;

import com.moviebooking.domain.model.Screen;
import com.moviebooking.domain.model.Theatre;
import com.moviebooking.dto.ScreenRequest;
import com.moviebooking.dto.ScreenResponse;
import org.springframework.stereotype.Component;

@Component
public class ScreenMapper {

    public Screen toEntity(ScreenRequest request, Theatre theatre){
        if (request == null){
            throw new IllegalArgumentException("Screen request cannot be null");
        }
        if (theatre == null){
            throw new IllegalArgumentException("Theatre can not be null");
        }
        return new Screen(
                request.getName(),
                request.getScreenType(),
                theatre
        );
    }

    public ScreenResponse toResponse(Screen screen){
        if (screen == null){
            throw new IllegalArgumentException("Screen cannot be null");
        }
        return new ScreenResponse(
                screen.getId(),
                screen.getTheatre().getId(),
                screen.getName(),
                screen.getTheatre().getName(),
                screen.getScreenType()
        );
    }
}
