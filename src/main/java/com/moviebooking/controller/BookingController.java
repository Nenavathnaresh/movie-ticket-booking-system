package com.moviebooking.controller;

import com.moviebooking.domain.model.Booking;
import com.moviebooking.domain.model.Show;
import com.moviebooking.domain.model.ShowSeat;
import com.moviebooking.domain.model.User;
import com.moviebooking.dto.BookingRequest;
import com.moviebooking.dto.BookingResponse;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.mapper.BookingMapper;
import com.moviebooking.repository.ShowSeatRepository;
import com.moviebooking.service.BookingSearchService;
import com.moviebooking.service.BookingService;
import com.moviebooking.service.ShowSearchService;
import com.moviebooking.service.UserService;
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

    public BookingController(BookingSearchService bookingSearchService, UserService userService, BookingMapper bookingMapper,
    BookingService bookingService, ShowSearchService showSearchService, ShowSeatRepository showSeatRepository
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
        this.bookingSearchService = bookingSearchService;
        this.userService = userService;
        this.bookingMapper = bookingMapper;
        this.bookingService = bookingService;
        this.showSearchService = showSearchService;
        this.showSeatRepository = showSeatRepository;
    }

    @GetMapping("/bookings/{bookingId}")
    public BookingResponse getBookingById(@PathVariable UUID bookingId){
        Booking booking = bookingSearchService.getBookingById(bookingId);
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
            @RequestBody BookingRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Booking request cannot be null");
        }
        if (request.getShowSeatIds() == null || request.getShowSeatIds().isEmpty()) {
            throw new IllegalArgumentException("At least one seat must be selected");
        }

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
}
