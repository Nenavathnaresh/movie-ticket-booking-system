package com.moviebooking.domain.model;

import java.util.UUID;

public class Movie {
    private final UUID id;
    private final String title;
    private final int durationInMinutes;
    private final String language;
    private final String genre;

    public Movie(String title, int durationInMinutes, String language, String genre){
        if(title == null || title.trim().isEmpty()){
            throw new IllegalArgumentException("Movie title cannot be null or empty");
        }
        if(durationInMinutes <= 0){
            throw new IllegalArgumentException("Movie duration must be greater than zero");
        }
        if(language == null || language.trim().isEmpty()){
            throw new IllegalArgumentException("Movie language cannot be null or empty");
        }
        if (genre == null || genre.trim().isEmpty()){
            throw new IllegalArgumentException("Movie genre cannot be null or empty");
        }
        this.id = UUID.randomUUID();
        this.title = title.trim();
        this.durationInMinutes = durationInMinutes;
        this.language = language.trim();
        this.genre = genre.trim();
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

    public UUID getId() {
        return id;
    }
}
