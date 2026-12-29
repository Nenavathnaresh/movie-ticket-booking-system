package com.moviebooking.dto;

public class MovieCastResponse {

    private final String name;
    private final String role;
    private final String characterName;
    private final String imageUrl;
    private final int displayOrder;

    public MovieCastResponse(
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