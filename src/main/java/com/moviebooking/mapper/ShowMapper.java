package com.moviebooking.mapper;

import com.moviebooking.domain.model.Movie;
import com.moviebooking.domain.model.Screen;
import com.moviebooking.domain.model.Show;
import com.moviebooking.dto.ShowRequest;
import com.moviebooking.dto.ShowResponse;
import org.springframework.stereotype.Component;

@Component
public class ShowMapper {

    public Show toEntity(ShowRequest request, Movie movie, Screen screen) {
        if (request == null) {
            throw new IllegalArgumentException("ShowRequest cannot be null");
        }
        if (movie == null) {
            throw new IllegalArgumentException("Movie cannot be null");
        }
        if (screen == null) {
            throw new IllegalArgumentException("Screen cannot be null");
        }

        return new Show(movie, screen, request.getStartTime());
    }

    public ShowResponse toResponse(Show show){
        if (show == null){
            throw new IllegalArgumentException("Show can't be null");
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
