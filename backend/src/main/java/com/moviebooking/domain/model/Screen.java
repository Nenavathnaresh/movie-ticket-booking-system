package com.moviebooking.domain.model;

import com.moviebooking.domain.enums.ScreenType;

import java.util.UUID;

public class Screen {
    private final UUID id;
    private final String name;
    private final ScreenType screenType;
    private final Theatre theatre;

    public Screen(String name, ScreenType screenType, Theatre theatre){
        if (name == null || name.isBlank()){
            throw new IllegalArgumentException("Screen name cannot be null or empty");
        }

        if (screenType == null) {
            throw new IllegalArgumentException("Screen type cannot be null");
        }

        if (theatre == null) {
            throw new IllegalArgumentException("Theatre cannot be null");
        }

        this.id = UUID.randomUUID();
        this.name = name.trim();
        this.screenType = screenType;
        this.theatre = theatre;

    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ScreenType getScreenType() {
        return screenType;
    }

    public Theatre getTheatre() {
        return theatre;
    }
}
