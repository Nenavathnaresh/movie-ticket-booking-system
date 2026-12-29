package com.moviebooking.dto;

import com.moviebooking.domain.enums.MovieStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public class MovieRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title cannot exceed 200 characters")
    private final String title;

    private final String subtitle;

    @Min(value = 1, message = "Duration must be greater than zero")
    private final int durationInMinutes;

    @NotBlank(message = "Language is required")
    @Size(max = 50, message = "Language cannot exceed 50 characters")
    private final String language;

    @NotEmpty(message = "At least one genre is required")
    private final List<
            @NotBlank(message = "Genre cannot be empty")
            @Size(max = 80, message = "Genre cannot exceed 80 characters")
                    String
            > genres;

    @DecimalMin(value = "0.0", message = "Rating cannot be less than zero")
    @DecimalMax(value = "10.0", message = "Rating cannot exceed 10")
    private final BigDecimal rating;

    @NotNull(message = "Movie status is required")
    private final MovieStatus status;

    private final boolean featured;

    private final String posterUrl;

    private final String backdropUrl;

    @Min(value = 1, message = "Release year must be greater than zero")
    private final Integer releaseYear;

    private final String overview;

    @Size(max = 200, message = "Director name cannot exceed 200 characters")
    private final String director;

    @Size(max = 200, message = "Producer name cannot exceed 200 characters")
    private final String producer;

    @Valid
    private final List<MovieCastRequest> cast;

    public MovieRequest(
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
            List<MovieCastRequest> cast
    ) {
        this.title = title;
        this.subtitle = subtitle;
        this.durationInMinutes = durationInMinutes;
        this.language = language;
        this.genres = genres;
        this.rating = rating;
        this.status = status;
        this.featured = featured;
        this.posterUrl = posterUrl;
        this.backdropUrl = backdropUrl;
        this.releaseYear = releaseYear;
        this.overview = overview;
        this.director = director;
        this.producer = producer;
        this.cast = cast;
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

    public MovieStatus getStatus() {
        return status;
    }

    public boolean isFeatured() {
        return featured;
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

    public List<MovieCastRequest> getCast() {
        return cast;
    }
}