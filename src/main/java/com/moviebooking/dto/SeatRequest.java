package com.moviebooking.dto;

import com.moviebooking.domain.enums.SeatType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SeatRequest {
    @NotBlank(message = "Seat number is required")
    private final String seatNumber;

    @NotBlank(message = "Seat row is required")
    private final String row;

    @NotNull(message = "SeatType is required")
    private final SeatType seatType;

    public SeatRequest(String seatNumber, String row, SeatType seatType) {
        this.seatNumber = seatNumber;
        this.row = row;
        this.seatType = seatType;
    }

    public @NotBlank(message = "Seat number is required") String getSeatNumber() {
        return seatNumber;
    }

    public @NotBlank(message = "Seat row is required") String getRow() {
        return row;
    }

    public @NotNull(message = "SeatType is required") SeatType getSeatType() {
        return seatType;
    }
}
