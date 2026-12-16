
package com.moviebooking.repository;

import com.moviebooking.domain.enums.BookingSortField;
import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.domain.enums.SortDirection;
import com.moviebooking.domain.model.Booking;
import com.moviebooking.domain.model.User;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;

@Repository
public class BookingRepository {

    private final List<Booking> bookings = new ArrayList<>();

    public void save(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking can't be null");
        }

        boolean alreadyExists = bookings.stream()
                .anyMatch(existingBooking ->
                        existingBooking.getId().equals(booking.getId()));

        if (alreadyExists) {
            throw new IllegalArgumentException("Booking already exists");
        }

        bookings.add(booking);
    }

    public Optional<Booking> findById(UUID bookingId) {
        if (bookingId == null) {
            throw new IllegalArgumentException("Booking ID can't be null");
        }

        return bookings.stream()
                .filter(booking -> booking.getId().equals(bookingId))
                .findFirst();
    }

    public List<Booking> findByUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User can't be null");
        }

        return bookings.stream()
                .filter(booking ->
                        booking.getUser().getId().equals(user.getId()))
                .toList();
    }

    public List<Booking> findAll() {
        return List.copyOf(bookings);
    }

    public List<Booking> findByUserAndPagination(
            User user, int currentPage, int pageSize) {

        if (user == null) {
            throw new IllegalArgumentException("User can't be null");
        }

        if (currentPage < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }

        if (pageSize <= 0) {
            throw new IllegalArgumentException("Page size must be greater than zero");
        }

        // First retrieve bookings belonging to this user.
        List<Booking> userBookings = findByUser(user).stream()
                .sorted(Comparator.comparing(Booking::getBookingTime).reversed().thenComparing(Booking::getId))
                .toList();

        // Calculate the starting index.
        long startIndex = (long) currentPage * pageSize;

        // Requested page is beyond the available records.
        if (startIndex >= userBookings.size()) {
            return List.of();
        }

        int fromIndex = (int) startIndex;
        int toIndex = (int) Math.min(
                (long) fromIndex + pageSize,
                userBookings.size()
        );

        // Return only the requested page.
        return List.copyOf(userBookings.subList(fromIndex, toIndex));
    }

    public long countByUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User can't be null");
        }

        return bookings.stream()
                .filter(booking ->
                        booking.getUser().getId().equals(user.getId()))
                .count();
    }

    public List<Booking> findByUserAndStatusAndPagination(
            User user,
            BookingStatus status,
            int currentPage,
            int pageSize
    ){

        if (user == null) {
            throw new IllegalArgumentException("User can't be null");
        }

        if (currentPage < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }

        if (pageSize <= 0) {
            throw new IllegalArgumentException("Page size must be greater than zero");
        }

        if (status == null) {
            throw new IllegalArgumentException("Booking status can't be null");
        }

        // First retrieve bookings belonging to this user.
        List<Booking> userBookings = findByUser(user).stream()
                .filter(booking -> booking.getStatus() == status)
                .sorted(Comparator.comparing(Booking::getBookingTime).reversed().thenComparing(Booking::getId))
                .toList();

        // Calculate the starting index.
        long startIndex = (long) currentPage * pageSize;

        // Requested page is beyond the available records.
        if (startIndex >= userBookings.size()) {
            return List.of();
        }

        int fromIndex = (int) startIndex;
        int toIndex = (int) Math.min(
                (long) fromIndex + pageSize,
                userBookings.size()
        );

        // Return only the requested page.
        return List.copyOf(userBookings.subList(fromIndex, toIndex));
    }

    public long countByUserAndStatus(User user, BookingStatus status){
        if (user == null) {
            throw new IllegalArgumentException("User can't be null");
        }

        if (status == null) {
            throw new IllegalArgumentException("Booking status can't be null");
        }

        return bookings.stream()
                .filter(booking ->
                        booking.getUser().getId().equals(user.getId()))
                .filter(booking -> booking.getStatus() == status)
                .count();
    }


    public List<Booking> findByUserAndFilters(
            User user,
            BookingStatus status,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            int currentPage,
            int pageSize,
            BookingSortField sortBy,
            SortDirection direction
    ) {
        if (user == null) {
            throw new IllegalArgumentException("User can't be null");
        }

        if (currentPage < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }

        if (pageSize <= 0) {
            throw new IllegalArgumentException(
                    "Page size must be greater than zero"
            );
        }

        if (sortBy == null || direction == null) {
            throw new IllegalArgumentException(
                    "Sort field and direction can't be null"
            );
        }

        validateDateRange(startDateTime, endDateTime);

        List<Booking> filteredBookings =
                findMatchingBookings(
                        user,
                        status,
                        startDateTime,
                        endDateTime
                );

        // Sort before pagination
        filteredBookings.sort(
                getBookingComparator(sortBy, direction)
        );

        long startIndex = (long) currentPage * pageSize;

        if (startIndex >= filteredBookings.size()) {
            return List.of();
        }

        int fromIndex = (int) startIndex;

        int toIndex = Math.min(
                fromIndex + pageSize,
                filteredBookings.size()
        );

        return List.copyOf(
                filteredBookings.subList(fromIndex, toIndex)
        );
    }

    public long countByUserAndFilters(
            User user,
            BookingStatus status,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime
    ) {
        if (user == null) {
            throw new IllegalArgumentException("User can't be null");
        }

        validateDateRange(startDateTime, endDateTime);

        return findMatchingBookings(
                user, status, startDateTime, endDateTime
        ).size();
    }

    // Shared filtering logic
    private List<Booking> findMatchingBookings(
            User user,
            BookingStatus status,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime
    ) {
        return bookings.stream()
                .filter(booking ->
                        booking.getUser().getId().equals(user.getId()))
                .filter(booking ->
                        status == null || booking.getStatus() == status)
                .filter(booking ->
                        startDateTime == null ||
                                !booking.getBookingTime().isBefore(startDateTime))
                .filter(booking ->
                        endDateTime == null ||
                                booking.getBookingTime().isBefore(endDateTime))
                .toList();
    }

    // Validate date range
    private void validateDateRange(
            LocalDateTime startDateTime,
            LocalDateTime endDateTime
    ) {
        if (startDateTime != null
                && endDateTime != null
                && !startDateTime.isBefore(endDateTime)) {
            throw new IllegalArgumentException(
                    "Start date must be before end date"
            );
        }
    }

    private Comparator<Booking> getBookingComparator(
            BookingSortField sortBy,
            SortDirection direction
    ) {
        Comparator<Booking> comparator = switch (sortBy) {
            case BOOKING_TIME ->
                    Comparator.comparing(Booking::getBookingTime);

            case TOTAL_AMOUNT ->
                    Comparator.comparing(Booking::getTotalAmount);

            case STATUS ->
                    Comparator.comparing(
                            booking -> booking.getStatus().name()
                    );
        };

        if (direction == SortDirection.DESC) {
            comparator = comparator.reversed();
        }

        return comparator.thenComparing(Booking::getId);
    }

}
