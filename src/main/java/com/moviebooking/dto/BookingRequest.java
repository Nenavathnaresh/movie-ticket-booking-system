
package com.moviebooking.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public class BookingRequest {

    @NotNull(message = "User ID is required")
    private final UUID userId;

    @NotNull(message = "Show ID is required")
    private final UUID showId;

    @NotEmpty(message = "At least one seat must be selected")
    private final List<@NotNull(message = "Seat ID cannot be null") UUID> showSeatIds;

    public BookingRequest(UUID userId, UUID showId, List<UUID> showSeatIds) {
        this.userId = userId;
        this.showId = showId;
        this.showSeatIds = showSeatIds == null ? null : List.copyOf(showSeatIds);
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
