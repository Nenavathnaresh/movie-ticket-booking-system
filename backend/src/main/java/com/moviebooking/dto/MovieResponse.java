package com.moviebooking.dto;

import com.moviebooking.domain.enums.MovieStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class MovieResponse {

    private final UUID id;
    private final String title;
    private final String subtitle;
    private final int durationInMinutes;
    private final String language;
    private final List<String> genres;
    private final BigDecimal rating;
    private final MovieStatus status;
    private final boolean featured;
    private final String posterUrl;
    private final String backdropUrl;
    private final Integer releaseYear;
    private final String overview;
    private final String director;
    private final String producer;
    private final List<MovieCastResponse> cast;

    public MovieResponse(
            UUID id,
            String title,
            String subtitle,
            int durationInMinutes,
            String language,
            List<String> genres,
            BigDecimal rating,
            MovieStatus status,
            boolean featured,
            String posterUrl,
            String backdropUrl,
            Integer releaseYear,
            String overview,
            String director,
            String producer,
            List<MovieCastResponse> cast
    ) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.durationInMinutes = durationInMinutes;
        this.language = language;
        this.genres = genres == null ? List.of() : List.copyOf(genres);
        this.rating = rating;
        this.status = status;
        this.featured = featured;
        this.posterUrl = posterUrl;
        this.backdropUrl = backdropUrl;
        this.releaseYear = releaseYear;
        this.overview = overview;
        this.director = director;
        this.producer = producer;
        this.cast = cast == null ? List.of() : List.copyOf(cast);
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public int getDurationInMinutes() {
        return durationInMinutes;
    }

    public String getLanguage() {
        return language;
    }

    public List<String> getGenres() {
        return genres;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public String getBackdropUrl() {
        return backdropUrl;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public String getOverview() {
        return overview;
    }

    public String getDirector() {
        return director;
    }

    public String getProducer() {
        return producer;
    }

    public List<MovieCastResponse> getCast() {
        return cast;
    }

    public MovieStatus getStatus() {
        return status;
    }

    public boolean isFeatured() {
        return featured;
    }
}