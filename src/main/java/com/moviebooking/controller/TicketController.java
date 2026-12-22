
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
import com.moviebooking.security.CustomUserDetails;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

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
            @PathVariable UUID ticketId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {

        TicketEntity ticket = ticketService.getTicketById(ticketId);
        validateUserAccess(
                ticket.getBooking().getUser().getId(),
                currentUser
        );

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
            @PathVariable String ticketNumber,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        TicketEntity ticket =
                ticketService.getTicketByNumber(ticketNumber);
        validateUserAccess(
                ticket.getBooking().getUser().getId(),
                currentUser
        );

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
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        var booking = bookingSearchService.getBookingById(bookingId);
        validateUserAccess(
                booking.getUser().getId(),
                currentUser
        );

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
                    "You are not allowed to access this ticket"
            );
        }
    }
}
