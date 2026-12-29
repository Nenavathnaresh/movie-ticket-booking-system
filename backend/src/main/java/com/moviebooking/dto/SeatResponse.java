package com.moviebooking.dto;

import com.moviebooking.domain.enums.SeatType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class SeatResponse {

    private final UUID seatId;
    private final UUID screenId;
    private final String screenName;
    private final String seatNumber;
    private final String row;
    private final SeatType seatType;

    public SeatResponse(UUID seatId, UUID screenId, String screenName, String seatNumber, String row, SeatType seatType) {
        this.seatId = seatId;
        this.screenId = screenId;
        this.screenName = screenName;
        this.seatNumber = seatNumber;
        this.row = row;
        this.seatType = seatType;
    }

    public UUID getSeatId() {
        return seatId;
    }

    public UUID getScreenId() {
        return screenId;
    }

    public String getScreenName() {
        return screenName;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public String getRow() {
        return row;
    }

    public SeatType getSeatType() {
        return seatType;
    }
}
