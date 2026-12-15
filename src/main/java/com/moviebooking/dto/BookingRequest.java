package com.moviebooking.dto;

import java.util.List;
import java.util.UUID;

public class BookingRequest {
    private final UUID userId;
    private final UUID showId;
    private final List<UUID> showSeatIds;

    public BookingRequest(UUID userId, UUID showId, List<UUID> showSeatIds) {
        this.userId = userId;
        this.showId = showId;
        this.showSeatIds = List.copyOf(showSeatIds);
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getShowId() {
        return showId;
    }

    public List<UUID> getShowSeatIds() {
        return showSeatIds;
    }
}
