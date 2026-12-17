package com.moviebooking.dto;

import com.moviebooking.domain.enums.TicketStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class TicketResponse {
    private final UUID ticketId;
    private final String ticketNumber;
    private final LocalDateTime generatedAt;
    private final TicketStatus ticketStatus;
    private final BookingDetailsResponse bookingDetails;

    public TicketResponse(UUID ticketId, String ticketNumber, LocalDateTime generatedAt, TicketStatus ticketStatus, BookingDetailsResponse bookingDetails) {
        if (ticketId == null || ticketNumber == null || ticketNumber.isBlank()
                || generatedAt == null || ticketStatus == null || bookingDetails == null) {
            throw new IllegalArgumentException("Ticket response fields cannot be null or invalid");
        }
        this.ticketId = ticketId;
        this.ticketNumber = ticketNumber;
        this.generatedAt = generatedAt;
        this.ticketStatus = ticketStatus;
        this.bookingDetails = bookingDetails;
    }

    public UUID getTicketId() {
        return ticketId;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public TicketStatus getTicketStatus() {
        return ticketStatus;
    }

    public BookingDetailsResponse getBookingDetails() {
        return bookingDetails;
    }
}
