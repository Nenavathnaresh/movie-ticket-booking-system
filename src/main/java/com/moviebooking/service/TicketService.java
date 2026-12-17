package com.moviebooking.service;

import com.moviebooking.domain.enums.TicketStatus;
import com.moviebooking.domain.model.Booking;
import com.moviebooking.domain.model.Ticket;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TicketService {
    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        if (ticketRepository == null){
            throw new IllegalArgumentException("Ticket Repository can't be null");
        }
        this.ticketRepository = ticketRepository;
    }

    public Ticket generateTicket(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }

        if (ticketRepository.findByBooking(booking).isPresent()) {
            throw new IllegalStateException( "Ticket already exists for this booking" );
        }

        Ticket ticket = new Ticket(booking);
        ticketRepository.save(ticket);

        return ticket;
    }

    public Ticket getTicketById(UUID ticketId){
        if (ticketId == null){
            throw new IllegalArgumentException("Ticket ID cannot be null");
        }
        return ticketRepository.findById(ticketId).orElseThrow(()->new ResourceNotFoundException("Ticket not found with ID " + ticketId));
    }

    public Ticket getTicketByNumber(String ticketNumber){
        if (ticketNumber == null || ticketNumber.isBlank()){
            throw new IllegalArgumentException("Ticket number cannot be null or blank");
        }
        return ticketRepository.findByTicketNumber(ticketNumber).orElseThrow(()->new ResourceNotFoundException("Ticket not found with number " + ticketNumber));
    }

    public Ticket getTicketByBooking(Booking booking){
        if (booking == null){
            throw new IllegalArgumentException("Booking cannot be null");
        }
        return ticketRepository.findByBooking(booking).orElseThrow(()->new ResourceNotFoundException("Ticket not found for booking ID " + booking.getId()));
    }

    public void cancelTicketForBooking(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }

        ticketRepository.findByBooking(booking)
                .ifPresent(ticket -> {
                    if (ticket.getStatus() == TicketStatus.ACTIVE) {
                        ticket.cancelTicket();
                    }
                });
    }
}
