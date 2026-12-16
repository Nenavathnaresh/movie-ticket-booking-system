package com.moviebooking.service;

import com.moviebooking.domain.model.Booking;
import com.moviebooking.domain.model.User;
import com.moviebooking.exception.AccessDeniedException;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class BookingSearchService {
    private final BookingRepository bookingRepository;
    public BookingSearchService(BookingRepository bookingRepository) {
        if (bookingRepository == null){
            throw new IllegalArgumentException("Booking Repository can not be null");
        }
        this.bookingRepository = bookingRepository;
    }

    public List<Booking> getUserBookings(User user){
        if (user == null){
            throw new IllegalArgumentException("User can't be null");
        }
        return bookingRepository.findByUser(user);
    }

    public List<Booking> getAllBookings(){
        return bookingRepository.findAll();
    }

    public Booking getBookingById(UUID bookingId){
        if (bookingId == null){
            throw new IllegalArgumentException("Booking ID can't be null");
        }
        return bookingRepository.findById(bookingId).orElseThrow(()-> new ResourceNotFoundException("Booking not found with ID: " + bookingId));
    }

    public Booking getUserBooking(UUID bookingId, User user){
        if (bookingId == null){
            throw new IllegalArgumentException("Booking ID can't be null");
        }
        if (user == null){
            throw new IllegalArgumentException("User can't be null");
        }

        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));
        if (!booking.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException(
                    "You are not authorized to access this booking"
            );
        }
        return booking;
    }
}
