package com.moviebooking.mapper;

import com.moviebooking.domain.model.Theatre;
import com.moviebooking.dto.TheatreRequest;
import com.moviebooking.dto.TheatreResponse;
import org.springframework.stereotype.Component;

@Component
public class TheatreMapper {

    public Theatre toEntity(TheatreRequest request) {

        if (request == null){
            throw new IllegalArgumentException("Request cannot be null");
        }

        return new Theatre(
                request.getName(),
                request.getCity(),
                request.getAddress()
        );
    }

    public TheatreResponse toResponse(Theatre theatre) {

        if (theatre == null){
            throw new IllegalArgumentException("Theatre cannot be null");
        }

        return new TheatreResponse(
                theatre.getId(),
                theatre.getName(),
                theatre.getCity(),
                theatre.getAddress()
        );
    }
}