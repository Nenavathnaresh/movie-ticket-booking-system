package com.moviebooking.mapper;

import com.moviebooking.persistence.entity.BookingEntity;
import com.moviebooking.dto.BookingResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BookingMapper {

    public BookingResponse toResponse(BookingEntity booking) {

        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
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