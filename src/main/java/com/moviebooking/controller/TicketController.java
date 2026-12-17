package com.moviebooking.controller;

import com.moviebooking.domain.model.Ticket;
import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.TicketResponse;
import com.moviebooking.mapper.TicketMapper;
import com.moviebooking.service.BookingSearchService;
import com.moviebooking.service.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class TicketController {
    private final TicketService ticketService;
    private final TicketMapper ticketMapper;
    private final BookingSearchService bookingSearchService;

    public TicketController(TicketService ticketService, TicketMapper ticketMapper, BookingSearchService bookingSearchService) {
        if (ticketService == null){
            throw new IllegalArgumentException("TicketService cannot be null");
        }
        if (ticketMapper == null){
            throw new IllegalArgumentException("TicketMapper cannot be null");
        }
        if (bookingSearchService == null){
            throw new IllegalArgumentException("BookingSearchService cannot be null");
        }
        this.ticketService = ticketService;
        this.ticketMapper = ticketMapper;
        this.bookingSearchService = bookingSearchService;
    }

    @GetMapping("/tickets/{ticketId}")
    public ResponseEntity<ApiResponse<TicketResponse>> getTicketById(@PathVariable UUID ticketId){
        Ticket ticket = ticketService.getTicketById(ticketId);
        TicketResponse ticketResponse = ticketMapper.toResponse(ticket);
        ApiResponse<TicketResponse> response = ApiResponse.success("Ticket retrieved successfully", ticketResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tickets/number/{ticketNumber}")
    public ResponseEntity<ApiResponse<TicketResponse>> getTicketByNumber(@PathVariable String ticketNumber){
        Ticket ticket = ticketService.getTicketByNumber(ticketNumber);
        TicketResponse ticketResponse = ticketMapper.toResponse(ticket);
        ApiResponse<TicketResponse> response = ApiResponse.success("Ticket retrieved successfully by ticket number", ticketResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/bookings/{bookingId}/ticket")
    public ResponseEntity<ApiResponse<TicketResponse>> getTicketByBookingId(@PathVariable UUID bookingId){
        Ticket ticket = ticketService.getTicketByBooking(bookingSearchService.getBookingById(bookingId));
        TicketResponse ticketResponse = ticketMapper.toResponse(ticket);
        ApiResponse<TicketResponse> response = ApiResponse.success("Booking ticket retrieved successfully", ticketResponse);
        return ResponseEntity.ok(response);
    }
}
