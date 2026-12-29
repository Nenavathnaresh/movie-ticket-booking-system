package com.moviebooking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MovieCastRequest {

    @NotBlank(message = "Cast member name is required")
    @Size(max = 200, message = "Cast member name cannot exceed 200 characters")
    private final String name;

    @NotBlank(message = "Cast member role is required")
    @Size(max = 100, message = "Cast member role cannot exceed 100 characters")
    private final String role;

    @Size(max = 200, message = "Character name cannot exceed 200 characters")
    private final String characterName;

    private final String imageUrl;

    @Min(value = 0, message = "Display order cannot be negative")
    private final int displayOrder;

    public MovieCastRequest(
            String name,
            String role,
            String characterName,
            String imageUrl,
            int displayOrder
    ) {
        this.name = name;
        this.role = role;
        this.characterName = characterName;
        this.imageUrl = imageUrl;
        this.displayOrder = displayOrder;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public String getCharacterName() {
        return characterName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}