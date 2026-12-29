
package com.moviebooking.controller;

import com.moviebooking.domain.enums.BookingSortField;
import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.domain.enums.SortDirection;
import com.moviebooking.dto.*;
import com.moviebooking.exception.AccessDeniedException;
import com.moviebooking.mapper.BookingMapper;
import com.moviebooking.persistence.entity.BookingEntity;
import com.moviebooking.persistence.entity.UserEntity;
import com.moviebooking.security.CustomUserDetails;
import com.moviebooking.service.*;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class BookingController {

    private final BookingSearchService bookingSearchService;
    private final UserService userService;
    private final BookingMapper bookingMapper;
    private final BookingService bookingService;
    private final BookingDetailsService bookingDetailsService;

    public BookingController(
            BookingSearchService bookingSearchService,
            UserService userService,
            BookingMapper bookingMapper,
            BookingService bookingService,
            BookingDetailsService bookingDetailsService
    ) {
        this.bookingSearchService = bookingSearchService;
        this.userService = userService;
        this.bookingMapper = bookingMapper;
        this.bookingService = bookingService;
        this.bookingDetailsService = bookingDetailsService;
    }

    @GetMapping("/users/{userId}/bookings/{bookingId}")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingById(
            @PathVariable UUID userId,
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        validateUserAccess(userId, currentUser);
        UserEntity user = userService.getUserById(userId);

        BookingEntity booking =
                bookingSearchService.getUserBooking(bookingId, user);

        BookingResponse bookingResponse =
                bookingMapper.toResponse(booking);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Booking retrieved successfully",
                        bookingResponse
                )
        );
    }

    @GetMapping("/users/{userId}/bookings")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<PageResponse<BookingResponse>>> getBookingByUserId(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "BOOKING_TIME") BookingSortField sortBy,
            @RequestParam(defaultValue = "DESC") SortDirection direction,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        validateUserAccess(userId, currentUser);
        UserEntity user = userService.getUserById(userId);

        PageResponse<BookingEntity> bookingPage =
                bookingSearchService.getUserBookings(
                        user,
                        page,
                        size,
                        status,
                        fromDate,
                        toDate,
                        sortBy,
                        direction
                );

        List<BookingResponse> bookingResponses =
                bookingPage.getContent()
                        .stream()
                        .map(bookingMapper::toResponse)
                        .toList();

        PageResponse<BookingResponse> responsePage =
                new PageResponse<>(
                        bookingResponses,
                        bookingPage.getCurrentPage(),
                        bookingPage.getPageSize(),
                        bookingPage.getTotalElements()
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "User bookings retrieved successfully",
                        responsePage
                )
        );
    }

    @PostMapping("/bookings")
    @Transactional
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        validateUserAccess(request.getUserId(), currentUser);
        BookingEntity booking = bookingService.createBooking(
                request.getUserId(),
                request.getShowId(),
                request.getShowSeatIds()
        );

        BookingResponse bookingResponse =
                bookingMapper.toResponse(booking);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        "Booking created successfully",
                        bookingResponse
                )
        );
    }

    @PostMapping("/users/{userId}/bookings/{bookingId}/cancel")
    @Transactional
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(
            @PathVariable UUID userId,
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        validateUserAccess(userId, currentUser);
        UserEntity user = userService.getUserById(userId);

        // Verify ownership before cancellation.
        bookingSearchService.getUserBooking(bookingId, user);

        // BookingService handles payment lookup, seat locking,
        // payment refund status, and booking cancellation.
        bookingService.cancelBooking(userId, bookingId);

        // Retrieve the updated booking.
        BookingEntity updatedBooking =
                bookingSearchService.getUserBooking(bookingId, user);

        BookingResponse bookingResponse =
                bookingMapper.toResponse(updatedBooking);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Booking cancelled successfully",
                        bookingResponse
                )
        );
    }

    @GetMapping("/users/{userId}/bookings/{bookingId}/details")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<BookingDetailsResponse>> getBookingDetails(
            @PathVariable UUID userId,
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        validateUserAccess(userId, currentUser);
        UserEntity user = userService.getUserById(userId);

        BookingDetailsResponse bookingDetails =
                bookingDetailsService.getBookingDetails(bookingId, user);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Booking details retrieved successfully",
                        bookingDetails
                )
        );
    }

    private void validateUserAccess(
            UUID requestedUserId,
            CustomUserDetails currentUser
    ) {
        boolean isAdmin = currentUser.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin &&
                !currentUser.getUser().getId().equals(requestedUserId)) {
            throw new AccessDeniedException(
                    "You are not allowed to access this user's data"
            );
        }
    }
}
