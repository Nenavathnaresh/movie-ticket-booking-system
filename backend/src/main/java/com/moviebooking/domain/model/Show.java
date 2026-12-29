package com.moviebooking.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Show {
    private final UUID id;
    private final Movie movie;
    private final Screen screen;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;

    public Show(Movie movie, Screen screen, LocalDateTime startTime) {
        if (movie == null){
            throw new IllegalArgumentException("Show movie cannot be null");
        }
        if (screen == null){
            throw new IllegalArgumentException("Show screen cannot be null");
        }
        if (startTime == null){
            throw new IllegalArgumentException("Show start cannot be null");
        }
        if (!startTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Show start time must be in the future");
        }
        this.id = UUID.randomUUID();
        this.movie = movie;
        this.screen = screen;
        this.startTime = startTime;
        this.endTime = startTime.plusMinutes(movie.getDurationInMinutes());
    }

    public UUID getId() {
        return id;
    }

    public Movie getMovie() {
        return movie;
    }

    public Screen getScreen() {
        return screen;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }
}
