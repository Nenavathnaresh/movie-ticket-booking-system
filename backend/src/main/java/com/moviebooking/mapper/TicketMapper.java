
package com.moviebooking.mapper;

import com.moviebooking.domain.model.Ticket;
import com.moviebooking.dto.TicketResponse;
import com.moviebooking.persistence.entity.TicketEntity;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {

    private final BookingDetailsMapper bookingDetailsMapper;

    public TicketMapper(BookingDetailsMapper bookingDetailsMapper) {
        if (bookingDetailsMapper == null) {
            throw new IllegalArgumentException(
                    "BookingDetailsMapper cannot be null"
            );
        }
        this.bookingDetailsMapper = bookingDetailsMapper;
    }

    public TicketResponse toResponse(TicketEntity ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null");
        }

        return new TicketResponse(
                ticket.getId(),
                ticket.getTicketNumber(),
                ticket.getGeneratedAt(),
                ticket.getStatus(),
                bookingDetailsMapper.toResponse(ticket.getBooking())
        );
    }
}
