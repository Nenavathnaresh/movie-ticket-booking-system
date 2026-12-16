package com.moviebooking.service;

import com.moviebooking.domain.enums.BookingSortField;
import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.domain.enums.SortDirection;
import com.moviebooking.domain.model.Booking;
import com.moviebooking.domain.model.User;
import com.moviebooking.dto.PageResponse;
import com.moviebooking.exception.AccessDeniedException;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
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


    public PageResponse<Booking> getUserBookings(
            User user, int currentPage, int pageSize) {

        // No status filter: retrieve all bookings.
        return getUserBookings(user, currentPage, pageSize, null);
    }

    public PageResponse<Booking> getUserBookings(
            User user,
            int currentPage,
            int pageSize,
            BookingStatus status) {

        if (user == null) {
            throw new IllegalArgumentException("User can't be null");
        }

        if (currentPage < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }

        if (pageSize <= 0) {
            throw new IllegalArgumentException(
                    "Page size must be greater than zero");
        }

        long totalElements;
        List<Booking> bookings;

        if (status == null) {
            // Without status filter
            totalElements = bookingRepository.countByUser(user);

            bookings = bookingRepository.findByUserAndPagination(
                    user, currentPage, pageSize);
        } else {
            // With status filter
            totalElements = bookingRepository.countByUserAndStatus(
                    user, status);

            bookings = bookingRepository.findByUserAndStatusAndPagination(
                    user, status, currentPage, pageSize);
        }

        return new PageResponse<>(
                bookings,
                currentPage,
                pageSize,
                totalElements
        );
    }


    public PageResponse<Booking> getUserBookings(
            User user,
            int currentPage,
            int pageSize,
            BookingStatus status,
            LocalDate fromDate,
            LocalDate toDate,
            BookingSortField sortBy,
            SortDirection direction
    ) {
        if (user == null) {
            throw new IllegalArgumentException("User can't be null");
        }

        if (currentPage < 0) {
            throw new IllegalArgumentException(
                    "Page cannot be negative"
            );
        }

        if (pageSize <= 0) {
            throw new IllegalArgumentException(
                    "Page size must be greater than zero"
            );
        }

        if (fromDate != null && toDate != null
                && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException(
                    "From date cannot be after to date"
            );
        }

        // Apply default sorting
        if (sortBy == null) {
            sortBy = BookingSortField.BOOKING_TIME;
        }

        if (direction == null) {
            direction = SortDirection.DESC;
        }

        // Convert calendar dates into an inclusive date range
        LocalDateTime startDateTime =
                fromDate == null ? null : fromDate.atStartOfDay();

        LocalDateTime endDateTime =
                toDate == null ? null : toDate.plusDays(1).atStartOfDay();

        // Retrieve total matching bookings
        long totalElements =
                bookingRepository.countByUserAndFilters(
                        user,
                        status,
                        startDateTime,
                        endDateTime
                );

        // Retrieve sorted and paginated bookings
        List<Booking> bookings =
                bookingRepository.findByUserAndFilters(
                        user,
                        status,
                        startDateTime,
                        endDateTime,
                        currentPage,
                        pageSize,
                        sortBy,
                        direction
                );

        return new PageResponse<>(
                bookings,
                currentPage,
                pageSize,
                totalElements
        );
    }


}
