package com.moviebooking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class MovieRequest {

    @NotBlank(message = "Title is required")
    private final String title;

    @Min(value = 1, message = "Duration must be greater than zero")
    private final int durationInMinutes;

    @NotBlank(message = "Language is required")
    private final String language;

    @NotBlank(message = "Genre is required")
    private final String genre;

    public MovieRequest(String title, int durationInMinutes, String language, String genre) {
        this.title = title;
        this.durationInMinutes = durationInMinutes;
        this.language = language;
        this.genre = genre;
    }

    public @NotBlank(message = "Title is required") String getTitle() {
        return title;
    }

    public @NotNull(message = "Duration is required") int getDurationInMinutes() {
        return durationInMinutes;
    }

    public @NotBlank(message = "Language is required") String getLanguage() {
        return language;
    }

    public @NotBlank(message = "Genre is required") String getGenre() {
        return genre;
    }
}
