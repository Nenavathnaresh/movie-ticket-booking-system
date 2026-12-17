package com.moviebooking.dto;

import com.moviebooking.domain.enums.ScreenType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ScreenRequest {

    @NotBlank(message = "Name is required")
    private final String name;

    @NotNull(message = "ScreenType is required")
    private final ScreenType screenType;

    public ScreenRequest(String name, ScreenType screenType) {
        this.name = name;
        this.screenType = screenType;
    }

    public @NotBlank(message = "Name is required") String getName() {
        return name;
    }

    public @NotNull(message = "ScreenType is required") ScreenType getScreenType() {
        return screenType;
    }
}
