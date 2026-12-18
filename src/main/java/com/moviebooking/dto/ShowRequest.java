package com.moviebooking.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public class ShowRequest {

    @NotNull(message = "Movie ID is required")
    private final UUID movieId;

    @NotNull(message = "Screen ID is required")
    private final UUID screenId;

    @NotNull(message = "Show start time is required")
    private final LocalDateTime startTime;

    public ShowRequest(UUID movieId, UUID screenId, LocalDateTime startTime) {
        this.movieId = movieId;
        this.screenId = screenId;
        this.startTime = startTime;
    }

    public @NotNull(message = "Movie ID is required") UUID getMovieId() {
        return movieId;
    }

    public @NotNull(message = "Screen ID is required") UUID getScreenId() {
        return screenId;
    }

    public @NotNull(message = "Show start time is required") LocalDateTime getStartTime() {
        return startTime;
    }
}