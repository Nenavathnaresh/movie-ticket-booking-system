package com.moviebooking.controller;

import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.domain.model.*;
import com.moviebooking.dto.BookingRequest;
import com.moviebooking.dto.BookingResponse;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.mapper.BookingMapper;
import com.moviebooking.repository.PaymentRepository;
import com.moviebooking.repository.ShowSeatRepository;
import com.moviebooking.service.BookingSearchService;
import com.moviebooking.service.BookingService;
import com.moviebooking.service.ShowSearchService;
import com.moviebooking.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    public BookingController(BookingSearchService bookingSearchService, UserService userService, BookingMapper bookingMapper,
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
        this.bookingSearchService = bookingSearchService;
        this.userService = userService;
        this.bookingMapper = bookingMapper;
        this.bookingService = bookingService;
        this.showSearchService = showSearchService;
        this.showSeatRepository = showSeatRepository;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/users/{userId}/bookings/{bookingId}")
    public BookingResponse getBookingById(
            @PathVariable UUID userId,
            @PathVariable UUID bookingId) {

        User user = userService.getUserById(userId);
        Booking booking = bookingSearchService.getUserBooking(bookingId, user);
        return bookingMapper.toResponse(booking);
    }

    @GetMapping("/users/{userId}/bookings")
    public List<BookingResponse> getBookingByUserId(@PathVariable UUID userId){
        User user = userService.getUserById(userId);
        List<Booking> bookings = bookingSearchService.getUserBookings(user);
        return bookings.stream().map(bookingMapper::toResponse).toList();
    }

    @PostMapping("/bookings")
    public ResponseEntity<BookingResponse> createBooking(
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

        // 4. Create booking (BookingService handles seat locking)
        Booking booking = bookingService.createBooking(user, show, selectedSeats);

        // 5. Convert to response
        BookingResponse response = bookingMapper.toResponse(booking);

        // 6. Return 201 Created
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/users/{userId}/bookings/{bookingId}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable UUID userId,
            @PathVariable UUID bookingId) {

        // 1. Retrieve the user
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

        // 4. Delegate cancellation to BookingService
        bookingService.cancelBooking(booking, payment);

        // 5. Return updated booking
        BookingResponse response = bookingMapper.toResponse(booking);

        return ResponseEntity.ok(response);
    }
}
