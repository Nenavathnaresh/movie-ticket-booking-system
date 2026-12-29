
package com.moviebooking.mapper;

import com.moviebooking.persistence.entity.MovieEntity;
import com.moviebooking.persistence.entity.ScreenEntity;
import com.moviebooking.persistence.entity.ShowEntity;
import com.moviebooking.dto.ShowRequest;
import com.moviebooking.dto.ShowResponse;
import org.springframework.stereotype.Component;

@Component
public class ShowMapper {

    public ShowEntity toEntity(
            ShowRequest request,
            MovieEntity movie,
            ScreenEntity screen
    ) {
        if (request == null) {
            throw new IllegalArgumentException("ShowRequest cannot be null");
        }

        if (movie == null) {
            throw new IllegalArgumentException("Movie cannot be null");
        }

        if (screen == null) {
            throw new IllegalArgumentException("Screen cannot be null");
        }

        return new ShowEntity(movie, screen, request.getStartTime());
    }

    public ShowResponse toResponse(ShowEntity show) {
        if (show == null) {
            throw new IllegalArgumentException("Show cannot be null");
        }

        return new ShowResponse(
                show.getId(),
                show.getMovie().getId(),
                show.getMovie().getTitle(),
                show.getMovie().getDurationInMinutes(),
                show.getScreen().getTheatre().getId(),
                show.getScreen().getTheatre().getName(),
                show.getScreen().getTheatre().getCity(),
                show.getScreen().getId(),
                show.getScreen().getName(),
                show.getScreen().getScreenType(),
                show.getStartTime(),
                show.getEndTime()
        );
    }
}
