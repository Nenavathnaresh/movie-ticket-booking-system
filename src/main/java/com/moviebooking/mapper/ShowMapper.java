package com.moviebooking.mapper;

import com.moviebooking.domain.model.Show;
import com.moviebooking.dto.ShowResponse;
import org.springframework.stereotype.Component;

@Component
public class ShowMapper {
    public ShowResponse toResponse(Show show){
        if (show == null){
            throw new IllegalArgumentException("Show can't be null");
        }

        return new ShowResponse(
                show.getId(),
                show.getMovie().getTitle(),
                show.getMovie().getDurationInMinutes(),
                show.getScreen().getTheatre().getName(),
                show.getScreen().getTheatre().getCity(),
                show.getScreen().getName(),
                show.getScreen().getScreenType(),
                show.getStartTime(),
                show.getEndTime()
        );
    }
}
