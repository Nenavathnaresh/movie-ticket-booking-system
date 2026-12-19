
package com.moviebooking.mapper;

import com.moviebooking.persistence.entity.MovieEntity;
import com.moviebooking.dto.MovieRequest;
import com.moviebooking.dto.MovieResponse;
import org.springframework.stereotype.Component;

@Component
public class MovieMapper {

    public MovieResponse toResponse(MovieEntity movie) {
        if (movie == null) {
            throw new IllegalArgumentException("Movie cannot be null");
        }

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDurationInMinutes(),
                movie.getLanguage(),
                movie.getGenre()
        );
    }

    public MovieEntity toEntity(MovieRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }

        return new MovieEntity(
                request.getTitle().trim(),
                request.getDurationInMinutes(),
                request.getLanguage().trim(),
                request.getGenre().trim()
        );
    }
}
