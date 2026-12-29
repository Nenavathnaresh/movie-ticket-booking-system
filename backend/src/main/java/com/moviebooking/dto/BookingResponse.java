package com.moviebooking.dto;

import com.moviebooking.domain.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class BookingResponse {
    private final UUID bookingId;
    private final String movieTitle;
    private final String theatreName;
    private final String screenName;
    private final LocalDateTime showStartTime;
    private final List<String> seatNumbers;
    private final BigDecimal totalAmount;
    private final BookingStatus bookingStatus;
    private final LocalDateTime bookingTime;

    public BookingResponse(UUID bookingId, String movieTitle, String theatreName, String screenName, LocalDateTime showStartTime, List<String> seatNumbers, BigDecimal totalAmount, BookingStatus bookingStatus, LocalDateTime bookingTime) {
        this.bookingId = bookingId;
        this.movieTitle = movieTitle;
        this.theatreName = theatreName;
        this.screenName = screenName;
        this.showStartTime = showStartTime;
        this.seatNumbers = List.copyOf(seatNumbers);
        this.totalAmount = totalAmount;
        this.bookingStatus = bookingStatus;
        this.bookingTime = bookingTime;
    }

    public UUID getBookingId() {
        return bookingId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public String getTheatreName() {
        return theatreName;
    }

    public String getScreenName() {
        return screenName;
    }

    public LocalDateTime getShowStartTime() {
        return showStartTime;
    }

    public List<String> getSeatNumbers() {
        return seatNumbers;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }
}
