package com.moviebooking.dto;

import com.moviebooking.domain.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class BookingDetailsResponse {

    private final UUID bookingId;

    // Movie details
    private final String movieTitle;
    private final String movieLanguage;
    private final String movieGenre;

    // Theatre and show details
    private final String theatreName;
    private final String screenName;
    private final LocalDateTime showStartTime;
    private final LocalDateTime showEndTime;

    // Booking details
    private final List<BookingSeatResponse> seats;
    private final BigDecimal totalAmount;
    private final BookingStatus bookingStatus;
    private final LocalDateTime bookingTime;

    // Payment details
    private final PaymentResponse payment;

    public BookingDetailsResponse(UUID bookingId, String movieTitle, String movieLanguage, String movieGenre, String theatreName, String screenName, LocalDateTime showStartTime, LocalDateTime showEndTime, List<BookingSeatResponse> seats, BigDecimal totalAmount, BookingStatus bookingStatus, LocalDateTime bookingTime, PaymentResponse payment) {
        this.bookingId = bookingId;
        this.movieTitle = movieTitle;
        this.movieLanguage = movieLanguage;
        this.movieGenre = movieGenre;
        this.theatreName = theatreName;
        this.screenName = screenName;
        this.showStartTime = showStartTime;
        this.showEndTime = showEndTime;
        this.seats = List.copyOf(seats);
        this.totalAmount = totalAmount;
        this.bookingStatus = bookingStatus;
        this.bookingTime = bookingTime;
        this.payment = payment;
    }

    public UUID getBookingId() {
        return bookingId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public String getMovieLanguage() {
        return movieLanguage;
    }

    public String getMovieGenre() {
        return movieGenre;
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

    public LocalDateTime getShowEndTime() {
        return showEndTime;
    }

    public List<BookingSeatResponse> getSeats() {
        return seats;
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

    public PaymentResponse getPayment() {
        return payment;
    }
}
