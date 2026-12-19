
package com.moviebooking.controller;

import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.TicketResponse;
import com.moviebooking.mapper.TicketMapper;
import com.moviebooking.persistence.entity.TicketEntity;
import com.moviebooking.service.BookingSearchService;
import com.moviebooking.service.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class TicketController {

    private final TicketService ticketService;
    private final TicketMapper ticketMapper;
    private final BookingSearchService bookingSearchService;

    public TicketController(
            TicketService ticketService,
            TicketMapper ticketMapper,
            BookingSearchService bookingSearchService
    ) {
        this.ticketService = ticketService;
        this.ticketMapper = ticketMapper;
        this.bookingSearchService = bookingSearchService;
    }

    @GetMapping("/tickets/{ticketId}")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<TicketResponse>> getTicketById(
            @PathVariable UUID ticketId
    ) {
        TicketEntity ticket = ticketService.getTicketById(ticketId);

        TicketResponse ticketResponse =
                ticketMapper.toResponse(ticket);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Ticket retrieved successfully",
                        ticketResponse
                )
        );
    }

    @GetMapping("/tickets/number/{ticketNumber}")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<TicketResponse>> getTicketByNumber(
            @PathVariable String ticketNumber
    ) {
        TicketEntity ticket =
                ticketService.getTicketByNumber(ticketNumber);

        TicketResponse ticketResponse =
                ticketMapper.toResponse(ticket);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Ticket retrieved successfully by ticket number",
                        ticketResponse
                )
        );
    }

    @GetMapping("/bookings/{bookingId}/ticket")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<TicketResponse>> getTicketByBookingId(
            @PathVariable UUID bookingId
    ) {
        var booking = bookingSearchService.getBookingById(bookingId);

        TicketEntity ticket =
                ticketService.getTicketByBooking(booking);

        TicketResponse ticketResponse =
                ticketMapper.toResponse(ticket);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Booking ticket retrieved successfully",
                        ticketResponse
                )
        );
    }
}
