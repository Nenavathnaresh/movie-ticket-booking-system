
package com.moviebooking.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BookingRequest {

    @NotNull(message = "User ID is required")
    private final UUID userId;

    @NotNull(message = "Show ID is required")
    private final UUID showId;

    @NotEmpty(message = "At least one seat must be selected")
    private final List<
            @NotNull(message = "Seat ID cannot be null")
                    UUID
            > showSeatIds;

    @JsonCreator
    public BookingRequest(
            @JsonProperty("userId") UUID userId,
            @JsonProperty("showId") UUID showId,
            @JsonProperty("showSeatIds") List<UUID> showSeatIds
    ) {
        this.userId = userId;
        this.showId = showId;
        this.showSeatIds = showSeatIds == null
                ? null
                : new ArrayList<>(showSeatIds);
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
