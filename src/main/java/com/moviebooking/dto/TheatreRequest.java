package com.moviebooking.dto;

import jakarta.validation.constraints.NotBlank;

public class TheatreRequest {

    @NotBlank(message = "Name is required")
    private final String name;

    @NotBlank(message = "City is required")
    private final String city;

    @NotBlank(message = "Address is required")
    private final String address;

    public TheatreRequest(String name, String city, String address) {
        this.name = name;
        this.city = city;
        this.address = address;
    }

    public @NotBlank(message = "Name is required") String getName() {
        return name;
    }

    public @NotBlank(message = "City is required") String getCity() {
        return city;
    }

    public @NotBlank(message = "Address is required") String getAddress() {
        return address;
    }
}
