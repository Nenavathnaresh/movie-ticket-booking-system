package com.moviebooking.service;

import com.moviebooking.domain.model.Booking;
import com.moviebooking.domain.model.User;
import com.moviebooking.dto.BookingDetailsResponse;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.mapper.BookingDetailsMapper;
import com.moviebooking.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class BookingDetailsService {
    private final BookingRepository bookingRepository;
    private final BookingDetailsMapper bookingDetailsMapper;
    private final BookingSearchService bookingSearchService;

    public BookingDetailsService(BookingRepository bookingRepository, BookingDetailsMapper bookingDetailsMapper, BookingSearchService bookingSearchService) {
        this.bookingRepository = bookingRepository;
        this.bookingDetailsMapper = bookingDetailsMapper;
        this.bookingSearchService = bookingSearchService;
    }

    public BookingDetailsResponse getBookingDetails(
            UUID bookingId,
            User user
    ) {

        if (bookingId == null){
            throw new IllegalArgumentException("BookingId can not be null");
        }
        if (user == null){
            throw new IllegalArgumentException("user can not be null");
        }

        Booking booking = bookingSearchService.getUserBooking(bookingId,user);

        return bookingDetailsMapper.toResponse(booking);

    }
}
