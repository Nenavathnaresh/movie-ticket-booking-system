
package com.moviebooking.mapper;

import com.moviebooking.domain.model.Booking;
import com.moviebooking.domain.model.Payment;
import com.moviebooking.domain.model.ShowSeat;
import com.moviebooking.dto.BookingDetailsResponse;
import com.moviebooking.dto.BookingSeatResponse;
import com.moviebooking.dto.PaymentResponse;
import com.moviebooking.repository.PaymentRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BookingDetailsMapper {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;

    public BookingDetailsMapper(
            PaymentRepository paymentRepository,
            PaymentMapper paymentMapper
    ) {
        this.paymentRepository = paymentRepository;
        this.paymentMapper = paymentMapper;
    }

    public BookingDetailsResponse toResponse(Booking booking) {

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking can't be null"
            );
        }

        // Convert ShowSeats into response DTOs
        List<BookingSeatResponse> seats =
                booking.getShowSeats()
                        .stream()
                        .map(showSeat -> new BookingSeatResponse(
                                showSeat.getSeat().getSeatNumber(),
                                showSeat.getSeat().getSeatType(),
                                showSeat.getPrice()
                        ))
                        .toList();

        // Retrieve associated payment
        Payment payment = paymentRepository
                .findByBooking(booking)
                .orElse(null);

        PaymentResponse paymentResponse =
                payment == null
                        ? null
                        : paymentMapper.toResponse(payment);

        return new BookingDetailsResponse(
                booking.getId(),
                booking.getShow().getMovie().getTitle(),
                booking.getShow().getMovie().getLanguage(),
                booking.getShow().getMovie().getGenre(),
                booking.getShow().getScreen().getTheatre().getName(),
                booking.getShow().getScreen().getName(),
                booking.getShow().getStartTime(),
                booking.getShow().getEndTime(),
                seats,
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getBookingTime(),
                paymentResponse
        );
    }
}
