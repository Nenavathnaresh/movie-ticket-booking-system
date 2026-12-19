
package com.moviebooking.service;

import com.moviebooking.domain.enums.TicketStatus;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.BookingEntity;
import com.moviebooking.persistence.entity.TicketEntity;
import com.moviebooking.persistence.repository.TicketJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TicketService {

    private final TicketJpaRepository ticketJpaRepository;

    public TicketService(TicketJpaRepository ticketJpaRepository) {
        if (ticketJpaRepository == null) {
            throw new IllegalArgumentException(
                    "Ticket repository can't be null"
            );
        }

        this.ticketJpaRepository = ticketJpaRepository;
    }

    @Transactional
    public TicketEntity generateTicket(BookingEntity booking) {

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking cannot be null"
            );
        }

        if (booking.getId() == null) {
            throw new IllegalArgumentException(
                    "Persisted booking is required"
            );
        }

        if (ticketJpaRepository.existsByBooking_Id(booking.getId())) {
            throw new IllegalStateException(
                    "Ticket already exists for this booking"
            );
        }

        TicketEntity ticket = new TicketEntity(booking);

        return ticketJpaRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public TicketEntity getTicketById(UUID ticketId) {

        if (ticketId == null) {
            throw new IllegalArgumentException(
                    "Ticket ID cannot be null"
            );
        }

        return ticketJpaRepository.findWithBookingById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ticket not found with ID " + ticketId
                        )
                );
    }

    @Transactional(readOnly = true)
    public TicketEntity getTicketByNumber(String ticketNumber) {

        if (ticketNumber == null || ticketNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Ticket number cannot be null or blank"
            );
        }

        return ticketJpaRepository
                .findByTicketNumberIgnoreCase(ticketNumber.trim())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ticket not found with number " + ticketNumber
                        )
                );
    }

    @Transactional(readOnly = true)
    public TicketEntity getTicketByBooking(BookingEntity booking) {

        if (booking == null || booking.getId() == null) {
            throw new IllegalArgumentException(
                    "Persisted booking is required"
            );
        }

        return ticketJpaRepository.findByBooking_Id(booking.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ticket not found for booking ID "
                                        + booking.getId()
                        )
                );
    }

    @Transactional
    public void cancelTicketForBooking(BookingEntity booking) {

        if (booking == null || booking.getId() == null) {
            throw new IllegalArgumentException(
                    "Persisted booking is required"
            );
        }

        ticketJpaRepository.findByBooking_Id(booking.getId())
                .ifPresent(ticket -> {
                    if (ticket.getStatus() == TicketStatus.ACTIVE) {
                        ticket.cancelTicket();
                    }
                });
    }
}
