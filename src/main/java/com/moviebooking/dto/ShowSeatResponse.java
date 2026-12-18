package com.moviebooking.dto;

import com.moviebooking.domain.enums.SeatType;
import com.moviebooking.domain.enums.ShowSeatStatus;

import java.math.BigDecimal;
import java.util.UUID;

public class ShowSeatResponse {
    private final UUID showSeatId;
    private final UUID showId;
    private final UUID seatId;
    private final String seatNumber;
    private final String row;
    private final SeatType seatType;
    private final BigDecimal price;
    private final ShowSeatStatus status;

    public ShowSeatResponse(UUID showSeatId, UUID showId, UUID seatId, String seatNumber, String row, SeatType seatType, BigDecimal price, ShowSeatStatus status) {
        this.showSeatId = showSeatId;
        this.showId = showId;
        this.seatId = seatId;
        this.seatNumber = seatNumber;
        this.row = row;
        this.seatType = seatType;
        this.price = price;
        this.status = status;
    }

    public UUID getShowSeatId() {
        return showSeatId;
    }

    public UUID getShowId() {
        return showId;
    }

    public UUID getSeatId() {
        return seatId;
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

    public BigDecimal getPrice() {
        return price;
    }

    public ShowSeatStatus getStatus() {
        return status;
    }
}
