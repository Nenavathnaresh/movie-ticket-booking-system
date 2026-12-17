package com.moviebooking.controller;

import com.moviebooking.domain.enums.BookingSortField;
import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.domain.enums.SortDirection;
import com.moviebooking.domain.model.*;
import com.moviebooking.dto.*;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.mapper.BookingMapper;
import com.moviebooking.repository.PaymentRepository;
import com.moviebooking.repository.ShowSeatRepository;
import com.moviebooking.service.*;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    private final ShowSearchService showSearchService;
    private final ShowSeatRepository showSeatRepository;
    private final PaymentRepository paymentRepository;
    private final BookingDetailsService bookingDetailsService;

    public BookingController(BookingSearchService bookingSearchService, UserService userService, BookingMapper bookingMapper, BookingDetailsService bookingDetailsService,
    BookingService bookingService, ShowSearchService showSearchService, ShowSeatRepository showSeatRepository, PaymentRepository paymentRepository
    ) {
        if (bookingSearchService == null) {
            throw new IllegalArgumentException("BookingSearchService can't be null");
        }
        if (userService == null) {
            throw new IllegalArgumentException("UserService can't be null");
        }
        if (bookingMapper == null) {
            throw new IllegalArgumentException("BookingMapper can't be null");
        }
        if (bookingService == null) {
            throw new IllegalArgumentException("BookingService can't be null");
        }
        if (showSearchService == null) {
            throw new IllegalArgumentException("ShowSearchService can't be null");
        }
        if (showSeatRepository == null) {
            throw new IllegalArgumentException("ShowSeatRepository can't be null");
        }
        if (paymentRepository == null) {
            throw new IllegalArgumentException("PaymentRepository can't be null");
        }
        if (bookingDetailsService == null) {
            throw new IllegalArgumentException("BookingDetailsService can't be null");
        }
        this.bookingSearchService = bookingSearchService;
        this.userService = userService;
        this.bookingMapper = bookingMapper;
        this.bookingService = bookingService;
        this.showSearchService = showSearchService;
        this.showSeatRepository = showSeatRepository;
        this.paymentRepository = paymentRepository;
        this.bookingDetailsService = bookingDetailsService;
    }

    @GetMapping("/users/{userId}/bookings/{bookingId}")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingById(
            @PathVariable UUID userId,
            @PathVariable UUID bookingId) {

        User user = userService.getUserById(userId);
        Booking booking = bookingSearchService.getUserBooking(bookingId, user);

        BookingResponse bookingResponse = bookingMapper.toResponse(booking);

        ApiResponse<BookingResponse> response =
                ApiResponse.success("Booking retrieved successfully", bookingResponse);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/users/{userId}/bookings")
    public ResponseEntity<ApiResponse<PageResponse<BookingResponse>>> getBookingByUserId(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "BOOKING_TIME")
            BookingSortField sortBy,

            @RequestParam(defaultValue = "DESC")
            SortDirection direction) {

        // 1. Retrieve user
        User user = userService.getUserById(userId);

        // 2. Retrieve paginated bookings
        PageResponse<Booking> bookingPage =
                bookingSearchService.getUserBookings( user, page, size, status, fromDate, toDate,sortBy, direction );

        // 3. Convert Booking entities into BookingResponse DTOs
        List<BookingResponse> bookingResponses =
                bookingPage.getContent()
                        .stream()
                        .map(bookingMapper::toResponse)
                        .toList();

        // 4. Create paginated response DTO
        PageResponse<BookingResponse> responsePage =
                new PageResponse<>(
                        bookingResponses,
                        bookingPage.getCurrentPage(),
                        bookingPage.getPageSize(),
                        bookingPage.getTotalElements()
                );

        // 5. Wrap in ApiResponse
        ApiResponse<PageResponse<BookingResponse>> response =
                ApiResponse.success(
                        "User bookings retrieved successfully",
                        responsePage
                );

        return ResponseEntity.ok(response);
    }



    @PostMapping("/bookings")
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @Valid @RequestBody BookingRequest request) {

        // 1. Fetch user
        User user = userService.getUserById(request.getUserId());

        // 2. Fetch show
        Show show = showSearchService.getShowById(request.getShowId());

        // 3. Fetch requested seats
        List<ShowSeat> selectedSeats = request.getShowSeatIds()
                .stream()
                .map(seatId -> showSeatRepository.findById(seatId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Show seat not found: " + seatId
                        )))
                .toList();

        // 4. Create booking
        Booking booking = bookingService.createBooking(user, show, selectedSeats);

        // 5. Convert to response
        BookingResponse bookingResponse = bookingMapper.toResponse(booking);

        ApiResponse<BookingResponse> response =
                ApiResponse.success("Booking created successfully", bookingResponse);

        // 6. Return 201 Created
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/users/{userId}/bookings/{bookingId}/cancel")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(
            @PathVariable UUID userId,
            @PathVariable UUID bookingId) {

        // 1. Retrieve user
        User user = userService.getUserById(userId);

        // 2. Verify booking ownership
        Booking booking = bookingSearchService.getUserBooking(bookingId, user);

        // 3. Retrieve payment only for confirmed bookings
        Payment payment = null;

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            payment = paymentRepository.findByBooking(booking)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Payment not found for booking: " + bookingId
                    ));
        }

        // 4. Cancel booking
        bookingService.cancelBooking(booking, payment);

        // 5. Map updated booking
        BookingResponse bookingResponse = bookingMapper.toResponse(booking);

        ApiResponse<BookingResponse> response =
                ApiResponse.success("Booking cancelled successfully", bookingResponse);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/users/{userId}/bookings/{bookingId}/details")
    public ResponseEntity<ApiResponse<BookingDetailsResponse>>
    getBookingDetails(
            @PathVariable UUID userId,
            @PathVariable UUID bookingId
    ) {

        // 1. Retrieve user
        User user = userService.getUserById(userId);

        // 2. Retrieve detailed booking response
        BookingDetailsResponse bookingDetails =
                bookingDetailsService.getBookingDetails(
                        bookingId,
                        user
                );

        // 3. Wrap response
        ApiResponse<BookingDetailsResponse> response =
                ApiResponse.success(
                        "Booking details retrieved successfully",
                        bookingDetails
                );

        return ResponseEntity.ok(response);
    }
}
