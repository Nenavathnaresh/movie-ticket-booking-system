package com.moviebooking.mapper;

import com.moviebooking.domain.model.Booking;
import com.moviebooking.dto.BookingResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BookingMapper {
    public BookingResponse toResponse(Booking booking) {
        // Convert Booking into BookingResponse
        if (booking == null){
            throw new IllegalArgumentException("Booking can't be null");
        }
        List<String> seatNumbers = booking.getShowSeats()
                .stream()
                .map(showSeat -> showSeat.getSeat().getSeatNumber())
                .toList();
        return new BookingResponse(
                booking.getId(),
                booking.getShow().getMovie().getTitle(),
                booking.getShow().getScreen().getTheatre().getName(),
                booking.getShow().getScreen().getName(),
                booking.getShow().getStartTime(),
                seatNumbers,
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getBookingTime()
        );
    }
}
