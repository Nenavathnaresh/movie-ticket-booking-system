package com.moviebooking.dto;

import java.util.UUID;

public class MovieResponse {
    private final UUID movieId;
    private final String title;
    private final int durationInMinutes;
    private final String language;
    private final String genre;

    public MovieResponse(UUID movieId, String title, int durationInMinutes, String language, String genre) {
        this.movieId = movieId;
        this.title = title;
        this.durationInMinutes = durationInMinutes;
        this.language = language;
        this.genre = genre;
    }

    public UUID getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public int getDurationInMinutes() {
        return durationInMinutes;
    }

    public String getLanguage() {
        return language;
    }

    public String getGenre() {
        return genre;
    }
}
