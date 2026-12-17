package com.moviebooking.mapper;

import com.moviebooking.domain.model.Movie;
import com.moviebooking.dto.MovieResponse;
import org.springframework.stereotype.Component;

@Component
public class MovieMapper {

    public MovieResponse toResponse(Movie movie){
        if (movie == null){
            throw new IllegalArgumentException("Movie can not be null");
        }

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDurationInMinutes(),
                movie.getLanguage(),
                movie.getGenre()
        );
    }
}
