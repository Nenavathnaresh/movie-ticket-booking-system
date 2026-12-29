package com.moviebooking.domain.model;

import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.domain.enums.ShowSeatStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Booking {
    private  final UUID id;
    private final User user;
    private final Show show;
    private final List<ShowSeat> showSeats;
    private final BigDecimal totalAmount;
    private final LocalDateTime bookingTime;
    private BookingStatus status;

    public Booking( User user,   Show show,  List<ShowSeat> showSeats ) {
        if (user == null){
            throw new IllegalArgumentException("Booking user can not be null");
        }
        if (show == null){
            throw new IllegalArgumentException("Booking show can not be null");
        }
        if (showSeats == null || showSeats.isEmpty()){
            throw new IllegalArgumentException("Booking showSeats can not be null or empty");
        }
        if (showSeats.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("ShowSeats cannot contain null values");
        }
        if (showSeats.stream().anyMatch(showSeat -> !show.equals(showSeat.getShow()))) {
            throw new IllegalArgumentException("All ShowSeats must belong to the same Show");
        }

        this.id = UUID.randomUUID();
        this.user = user;
        this.show = show;
        this.showSeats = List.copyOf(showSeats);
        this.totalAmount = showSeats.stream()
                .map(ShowSeat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.bookingTime = LocalDateTime.now();
        this.status = BookingStatus.PENDING;

    }

    public void confirmBooking(){
        if (status != BookingStatus.PENDING){
            throw new IllegalStateException( "Only pending bookings can be confirmed" );
        }
        status = BookingStatus.CONFIRMED;
    }
    public void cancelBooking(){
        if (status == BookingStatus.CANCELLED || status == BookingStatus.FAILED){
            throw new IllegalStateException("Booking cannot be cancelled in its current state");
        }
        status = BookingStatus.CANCELLED;
    }
    public void failBooking(){
        if (status != BookingStatus.PENDING){
            throw new IllegalStateException( "Only pending bookings can be failed" );
        }
        status = BookingStatus.FAILED;
    }

    public UUID getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Show getShow() {
        return show;
    }

    public List<ShowSeat> getShowSeats() {
        return showSeats;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }

    public BookingStatus getStatus() {
        return status;
    }
}
