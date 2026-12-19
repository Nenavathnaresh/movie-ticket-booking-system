package com.moviebooking.service;

import com.moviebooking.persistence.entity.UserEntity;
import com.moviebooking.dto.BookingDetailsResponse;
import com.moviebooking.mapper.BookingDetailsMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

@Service
public class BookingDetailsService {

    private final BookingDetailsMapper bookingDetailsMapper;
    private final BookingSearchService bookingSearchService;

    public BookingDetailsService(
            BookingDetailsMapper bookingDetailsMapper,
            BookingSearchService bookingSearchService
    ) {
        this.bookingDetailsMapper = Objects.requireNonNull(bookingDetailsMapper);
        this.bookingSearchService = Objects.requireNonNull(bookingSearchService);
    }

    @Transactional(readOnly = true)
    public BookingDetailsResponse getBookingDetails(
            UUID bookingId,
            UserEntity user
    ) {
        if (bookingId == null) {
            throw new IllegalArgumentException("BookingId cannot be null");
        }

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        var booking = bookingSearchService.getUserBooking(bookingId, user);

        return bookingDetailsMapper.toResponse(booking);
    }
}