package com.moviebooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TheatreRequest {

    @NotBlank(message = "Name is required")
    private final String name;

    @NotBlank(message = "City is required")
    private final String city;

    @NotBlank(message = "Address is required")
    private final String address;

    @Size(max = 2048, message = "Image URL cannot exceed 2048 characters")
    private final String imageUrl;

    public TheatreRequest(
            String name,
            String city,
            String address,
            String imageUrl
    ) {
        this.name = name;
        this.city = city;
        this.address = address;
        this.imageUrl = imageUrl;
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
}