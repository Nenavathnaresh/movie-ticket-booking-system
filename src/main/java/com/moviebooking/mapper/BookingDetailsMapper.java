package com.moviebooking.mapper;

import com.moviebooking.dto.BookingDetailsResponse;
import com.moviebooking.dto.BookingSeatResponse;
import com.moviebooking.dto.PaymentResponse;
import com.moviebooking.persistence.entity.BookingEntity;
import com.moviebooking.persistence.entity.PaymentEntity;
import com.moviebooking.persistence.repository.PaymentJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class BookingDetailsMapper {

    private final PaymentJpaRepository paymentJpaRepository;
    private final PaymentMapper paymentMapper;

    public BookingDetailsMapper(
            PaymentJpaRepository paymentJpaRepository,
            PaymentMapper paymentMapper
    ) {
        this.paymentJpaRepository = Objects.requireNonNull(paymentJpaRepository);
        this.paymentMapper = Objects.requireNonNull(paymentMapper);
    }

    public BookingDetailsResponse toResponse(BookingEntity booking) {

        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }

        List<BookingSeatResponse> seats = booking.getShowSeats()
                .stream()
                .map(showSeat -> new BookingSeatResponse(
                        showSeat.getSeat().getSeatNumber(),
                        showSeat.getSeat().getSeatType(),
                        showSeat.getPrice()
                ))
                .toList();

        PaymentEntity payment = paymentJpaRepository
                .findByBooking_Id(booking.getId())
                .orElse(null);

        PaymentResponse paymentResponse = payment == null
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