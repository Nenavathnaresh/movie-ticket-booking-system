package com.moviebooking.dto;

import java.util.UUID;

public class TheatreResponse {

    private final UUID theatreId;
    private final String name;
    private final String city;
    private final String address;
    private final String imageUrl;
    private final int screens;

    public TheatreResponse(
            UUID theatreId,
            String name,
            String city,
            String address,
            String imageUrl,
            int screens
    ) {
        this.theatreId = theatreId;
        this.name = name;
        this.city = city;
        this.address = address;
        this.imageUrl = imageUrl;
        this.screens = screens;
    }

    public UUID getTheatreId() {
        return theatreId;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        return address;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public int getScreens() {
        return screens;
    }
}