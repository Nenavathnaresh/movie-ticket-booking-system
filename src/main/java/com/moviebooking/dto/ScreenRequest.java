package com.moviebooking.dto;

import com.moviebooking.domain.enums.ScreenType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ScreenRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "ScreenType is required")
    private ScreenType screenType;

    @Min(value = 0, message = "Display order cannot be negative")
    private int displayOrder;

    public ScreenRequest() {
    }

    public ScreenRequest(
            String name,
            ScreenType screenType,
            int displayOrder
    ) {
        this.name = name;
        this.screenType = screenType;
        this.displayOrder = displayOrder;
    }

    // Backward compatibility
    public ScreenRequest(String name, ScreenType screenType) {
        this(name, screenType, 0);
    }

    public String getName() {
        return name;
    }

    public ScreenType getScreenType() {
        return screenType;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}