package com.moviebooking.service;

import com.moviebooking.domain.enums.BookingSortField;
import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.domain.enums.SortDirection;
import com.moviebooking.dto.PageResponse;
import com.moviebooking.exception.AccessDeniedException;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.BookingEntity;
import com.moviebooking.persistence.entity.UserEntity;
import com.moviebooking.persistence.repository.BookingJpaRepository;
import com.moviebooking.persistence.specification.BookingSpecification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BookingSearchService {

    private final BookingJpaRepository bookingJpaRepository;

    public BookingSearchService(
            BookingJpaRepository bookingJpaRepository
    ) {
        if (bookingJpaRepository == null) {
            throw new IllegalArgumentException(
                    "Booking repository cannot be null"
            );
        }

        this.bookingJpaRepository = bookingJpaRepository;
    }

    @Transactional(readOnly = true)
    public List<BookingEntity> getUserBookings(UserEntity user) {

        if (user == null) {
            throw new IllegalArgumentException(
                    "User cannot be null"
            );
        }

        return bookingJpaRepository.findByUser_Id(user.getId());
    }

    @Transactional(readOnly = true)
    public List<BookingEntity> getAllBookings() {
        return bookingJpaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public BookingEntity getBookingById(UUID bookingId) {

        if (bookingId == null) {
            throw new IllegalArgumentException(
                    "Booking ID cannot be null"
            );
        }

        return bookingJpaRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found with ID: " + bookingId
                ));
    }

    @Transactional(readOnly = true)
    public BookingEntity getUserBooking(
            UUID bookingId,
            UserEntity user
    ) {

        if (bookingId == null) {
            throw new IllegalArgumentException(
                    "Booking ID cannot be null"
            );
        }

        if (user == null) {
            throw new IllegalArgumentException(
                    "User cannot be null"
            );
        }

        BookingEntity booking = getBookingById(bookingId);

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException(
                    "You are not authorized to access this booking"
            );
        }

        return booking;
    }

    // Pagination without status filter
    @Transactional(readOnly = true)
    public PageResponse<BookingEntity> getUserBookings(
            UserEntity user,
            int currentPage,
            int pageSize
    ) {
        return getUserBookings(
                user,
                currentPage,
                pageSize,
                null
        );
    }

    // Pagination with optional status filter
    @Transactional(readOnly = true)
    public PageResponse<BookingEntity> getUserBookings(
            UserEntity user,
            int currentPage,
            int pageSize,
            BookingStatus status
    ) {
        return getUserBookings(
                user,
                currentPage,
                pageSize,
                status,
                null,
                null,
                BookingSortField.BOOKING_TIME,
                SortDirection.DESC
        );
    }

    // Pagination with status, date range and sorting
    @Transactional(readOnly = true)
    public PageResponse<BookingEntity> getUserBookings(
            UserEntity user,
            int currentPage,
            int pageSize,
            BookingStatus status,
            LocalDate fromDate,
            LocalDate toDate,
            BookingSortField sortBy,
            SortDirection direction
    ) {

        // 1. Validate inputs
        if (user == null) {
            throw new IllegalArgumentException(
                    "User cannot be null"
            );
        }

        if (user.getId() == null) {
            throw new IllegalArgumentException(
                    "User ID cannot be null"
            );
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

        // 2. Apply default sorting
        if (sortBy == null) {
            sortBy = BookingSortField.BOOKING_TIME;
        }

        if (direction == null) {
            direction = SortDirection.DESC;
        }

        // 3. Convert dates into a time range
        LocalDateTime startDateTime =
                fromDate == null
                        ? null
                        : fromDate.atStartOfDay();

        LocalDateTime endDateTime =
                toDate == null
                        ? null
                        : toDate.plusDays(1).atStartOfDay();

        // 4. Map allowed sort fields to entity properties
        String sortProperty = switch (sortBy) {
            case BOOKING_TIME -> "bookingTime";
            case TOTAL_AMOUNT -> "totalAmount";
            case STATUS -> "status";
        };

        Sort.Direction sortDirection =
                direction == SortDirection.ASC
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        // Add ID as a tie-breaker for consistent pagination
        Sort sort = Sort.by(sortDirection, sortProperty)
                .and(Sort.by(Sort.Direction.DESC, "id"));

        // 5. Create pageable request
        PageRequest pageable = PageRequest.of(
                currentPage,
                pageSize,
                sort
        );

        // 6. Build database filters
        var specification = BookingSpecification.withFilters(
                user.getId(),
                status,
                startDateTime,
                endDateTime
        );

        // 7. Execute database pagination and filtering
        Page<BookingEntity> bookingPage =
                bookingJpaRepository.findAll(
                        specification,
                        pageable
                );

        // 8. Return existing API pagination structure
        return new PageResponse<>(
                bookingPage.getContent(),
                currentPage,
                pageSize,
                bookingPage.getTotalElements()
        );
    }
}