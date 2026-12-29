package com.moviebooking.mapper;

import com.moviebooking.dto.MovieCastRequest;
import com.moviebooking.dto.MovieCastResponse;
import com.moviebooking.dto.MovieRequest;
import com.moviebooking.dto.MovieResponse;
import com.moviebooking.persistence.entity.MovieCastEntity;
import com.moviebooking.persistence.entity.MovieEntity;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Component
public class MovieMapper {

    public MovieResponse toResponse(MovieEntity movie) {

        if (movie == null) {
            throw new IllegalArgumentException("Movie cannot be null");
        }

        List<MovieCastResponse> castResponses = movie.getCast()
                .stream()
                .map(this::toCastResponse)
                .toList();

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getSubtitle(),
                movie.getDurationInMinutes(),
                movie.getLanguage(),
                movie.getGenres().stream().toList(),
                movie.getRating(),
                movie.getStatus(),
                movie.isFeatured(),
                movie.getPosterUrl(),
                movie.getBackdropUrl(),
                movie.getReleaseYear(),
                movie.getOverview(),
                movie.getDirector(),
                movie.getProducer(),
                castResponses
        );
    }

    private MovieCastResponse toCastResponse(
            MovieCastEntity castMember
    ) {

        return new MovieCastResponse(
                castMember.getName(),
                castMember.getRole(),
                castMember.getCharacterName(),
                castMember.getImageUrl(),
                castMember.getDisplayOrder()
        );
    }

    public MovieEntity toEntity(MovieRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }

        Set<String> genres = new LinkedHashSet<>(
                request.getGenres()
        );

        List<MovieCastEntity> castMembers =
                request.getCast() == null
                        ? List.of()
                        : request.getCast()
                        .stream()
                        .map(this::toCastEntity)
                        .toList();

        MovieEntity movie = new MovieEntity(
                request.getTitle(),
                request.getSubtitle(),
                request.getDurationInMinutes(),
                request.getLanguage(),
                genres,
                request.getRating(),
                request.getPosterUrl(),
                request.getBackdropUrl(),
                request.getReleaseYear(),
                request.getOverview(),
                request.getDirector(),
                request.getProducer(),
                castMembers
        );

        movie.updateStatus(request.getStatus());
        movie.updateFeatured(request.isFeatured());

        return movie;
    }

    private MovieCastEntity toCastEntity(
            MovieCastRequest request
    ) {

        return new MovieCastEntity(
                request.getName(),
                request.getRole(),
                request.getCharacterName(),
                request.getImageUrl(),
                request.getDisplayOrder()
        );
    }
}