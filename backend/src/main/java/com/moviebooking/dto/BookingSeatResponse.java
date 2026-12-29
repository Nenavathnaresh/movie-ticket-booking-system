package com.moviebooking.dto;

import com.moviebooking.domain.enums.SeatType;

import java.math.BigDecimal;

public class BookingSeatResponse {
    private final String seatNumber;
    private final SeatType seatType;
    private final BigDecimal price;

    public BookingSeatResponse(String seatNumber, SeatType seatType, BigDecimal price) {
        this.seatNumber = seatNumber;
        this.seatType = seatType;
        this.price = price;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public SeatType getSeatType() {
        return seatType;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
