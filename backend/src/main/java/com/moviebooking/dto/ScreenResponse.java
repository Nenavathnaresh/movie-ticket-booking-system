package com.moviebooking.dto;

import com.moviebooking.domain.enums.ScreenStatus;
import com.moviebooking.domain.enums.ScreenType;

import java.util.UUID;

public class ScreenResponse {

    private final UUID screenId;
    private final UUID theatreId;
    private final String name;
    private final String theatreName;
    private final ScreenType screenType;
    private final ScreenStatus status;
    private final int displayOrder;
    private final int totalSeats;

    public ScreenResponse(
            UUID screenId,
            UUID theatreId,
            String name,
            String theatreName,
            ScreenType screenType,
            ScreenStatus status,
            int displayOrder,
            int totalSeats
    ) {
        this.screenId = screenId;
        this.theatreId = theatreId;
        this.name = name;
        this.theatreName = theatreName;
        this.screenType = screenType;
        this.status = status;
        this.displayOrder = displayOrder;
        this.totalSeats = totalSeats;
    }

    public UUID getScreenId() {
        return screenId;
    }

    public UUID getTheatreId() {
        return theatreId;
    }

    public String getName() {
        return name;
    }

    public String getTheatreName() {
        return theatreName;
    }

    public ScreenType getScreenType() {
        return screenType;
    }

    public ScreenStatus getStatus() {
        return status;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public int getTotalSeats() {
        return totalSeats;
    }
}