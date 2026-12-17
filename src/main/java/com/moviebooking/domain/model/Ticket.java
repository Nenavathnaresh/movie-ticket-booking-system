
package com.moviebooking.domain.model;

import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.domain.enums.TicketStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.UUID;

public class Ticket {

    @NotNull
    private final UUID id;

    @NotNull
    private final Booking booking;

    @NotBlank
    private final String ticketNumber;

    @NotNull
    private final LocalDateTime generatedAt;

    @NotNull
    private TicketStatus status;

    public Ticket(Booking booking) {

        if (booking == null) {
            throw new IllegalArgumentException( "Booking can't be null" );
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException( "Ticket can only be generated for confirmed bookings" );
        }

        this.id = UUID.randomUUID();
        this.booking = booking;
        this.ticketNumber = generateTicketNumber();
        this.generatedAt = LocalDateTime.now();
        this.status = TicketStatus.ACTIVE;
    }

    private String generateTicketNumber() {
        return "TKT-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .toUpperCase();
    }

    public void cancelTicket() {
        if (status == TicketStatus.CANCELLED) {
            throw new IllegalStateException( "Ticket is already cancelled" );
        }

        status = TicketStatus.CANCELLED;
    }

    public UUID getId() {
        return id;
    }

    public Booking getBooking() {
        return booking;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public TicketStatus getStatus() {
        return status;
    }
}
