package com.moviebooking.repository;

import com.moviebooking.domain.model.Booking;
import com.moviebooking.domain.model.Ticket;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TicketRepository {
    private final List<Ticket> tickets = new ArrayList<>();

    public void save(Ticket ticket){
        if (ticket == null){
            throw new IllegalArgumentException("Ticket cannot be null");
        }
        boolean alreadyExists = tickets.stream().anyMatch(existingTicket -> existingTicket.getId().equals(ticket.getId()) || existingTicket.getTicketNumber().equalsIgnoreCase(ticket.getTicketNumber()));
        if (alreadyExists){
            throw new IllegalArgumentException("Ticket already exists");
        }
        boolean bookingAlreadyHasTicket = tickets.stream()
                .anyMatch(existingTicket ->
                        existingTicket.getBooking().getId()
                                .equals(ticket.getBooking().getId()));

        if (bookingAlreadyHasTicket) {
            throw new IllegalArgumentException(
                    "A ticket already exists for this booking"
            );
        }
        tickets.add(ticket);
    }

    public Optional<Ticket> findById(UUID id){
        if (id == null){
            throw new IllegalArgumentException("Ticket ID cannot be null");
        }
        return tickets.stream().filter(ticket -> ticket.getId().equals(id)).findFirst();
    }

    public Optional<Ticket> findByTicketNumber(String ticketNumber){
        if (ticketNumber == null || ticketNumber.isBlank()) {
            throw new IllegalArgumentException( "Ticket number cannot be null or blank" );
        }
        return tickets.stream().filter(ticket -> ticket.getTicketNumber().equalsIgnoreCase(ticketNumber)).findFirst();
    }

    public Optional<Ticket> findByBooking(Booking booking){
        if (booking == null){
            throw new IllegalArgumentException("Booking cannot be null");
        }
        return tickets.stream().filter(ticket -> ticket.getBooking().getId().equals(booking.getId())).findFirst();
    }

    public List<Ticket> findAll(){
        return List.copyOf(tickets);
    }
}
