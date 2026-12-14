package com.moviebooking.repository;

import com.moviebooking.domain.model.Booking;
import com.moviebooking.domain.model.User;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class BookingRepository {
    private final List<Booking> bookings = new ArrayList<>();

    public void save(Booking booking){
        if (booking == null){
            throw new IllegalArgumentException("Booking can't be null");
        }
        boolean alreadyExists = bookings.stream().anyMatch(existingBooking -> existingBooking.getId().equals(booking.getId()));
        if (alreadyExists){
            throw new IllegalArgumentException("Booking already exists");
        }
        bookings.add(booking);
    }

    public Optional<Booking> findById(UUID bookingId){
        if (bookingId == null){
            throw new IllegalArgumentException("Booking ID can't be null");
        }
        return bookings.stream().filter(booking -> booking.getId().equals(bookingId)).findFirst();
    }
    public List<Booking> findByUser(User user){
        if (user == null){
            throw new IllegalArgumentException("User can't be null");
        }
        return bookings.stream().filter(booking -> booking.getUser().equals(user)).toList();
    }
    public List<Booking> findAll(){
        return List.copyOf(bookings);
    }
}
