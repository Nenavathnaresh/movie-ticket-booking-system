package com.moviebooking.domain.model;

import com.moviebooking.domain.enums.SeatType;

import java.util.UUID;

public class Seat {
    private final UUID id;
    private final String seatNumber;
    private final String row;
    private final SeatType seatType;
    private final Screen screen;

    public Seat(String seatNumber, String row, SeatType seatType, Screen screen) {
        if (seatNumber == null || seatNumber.isBlank()){
            throw new IllegalArgumentException("Seat Number cannot be null or empty");
        }
        if (row == null || row.isBlank()){
            throw new IllegalArgumentException("Seat row cannot be null or empty");
        }

        if (seatType == null){
            throw new IllegalArgumentException("Seat type cannot be null");
        }
        if(screen == null){
            throw new IllegalArgumentException("Screen cannot be null");
        }

        this.id = UUID.randomUUID();
        this.seatNumber = seatNumber.trim();
        this.row = row.trim();
        this.seatType = seatType;
        this.screen = screen;
    }

    public UUID getId() {
        return id;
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

    public Screen getScreen() {
        return screen;
    }
}
